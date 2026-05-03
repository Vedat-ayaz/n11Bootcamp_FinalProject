package tr.com.vedatayaz.ecommerce.payment.service;

import com.iyzipay.Options;
import com.iyzipay.model.*;
import com.iyzipay.request.CreatePaymentRequest;
import com.iyzipay.request.CreateThreedsPaymentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentCompletedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentFailedPayload;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.payment.outbox.VedatOutboxService;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentRequest;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentResponse;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatSavedPaymentCardResponse;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPayment;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPaymentStatus;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatSavedPaymentCard;
import tr.com.vedatayaz.ecommerce.payment.feign.VedatOrderFeignClient;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatPaymentRepository;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatSavedPaymentCardRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class VedatPaymentServiceImpl implements VedatPaymentService {

    private final VedatPaymentRepository paymentRepository;
    private final VedatSavedPaymentCardRepository savedCardRepository;
    private final VedatOrderFeignClient orderFeignClient;
    private final VedatOutboxService outboxService;
    private final VedatCardEncryptionService cardEncryptionService;
    private final Options iyzicoOptions;

    @Value("${vedat.payment.callback-base-url}")
    private String callbackBaseUrl;

    @Override
    @Transactional
    public VedatPaymentResponse odemeBaslat(Long userId, String userEmail, VedatPaymentRequest request) {
        var card = kartBilgileriniHazirla(userId, request);
        String callbackToken = UUID.randomUUID().toString();
        String conversationId = "VDT-" + request.orderNumber() + "-" + System.currentTimeMillis();

        var payment = VedatPayment.builder()
                .orderNumber(request.orderNumber())
                .userId(userId)
                .amount(BigDecimal.ZERO)
                .status(VedatPaymentStatus.PENDING)
                .callbackToken(callbackToken)
                .iyzicoConversationId(conversationId)
                .build();

        var savedPayment = paymentRepository.save(payment);

        try {
            // Vedat: Sipariş detaylarını order-service'ten çek (tutar doğrulaması için)
            var orderRes = orderFeignClient.siparisBul(request.orderNumber());
            if (orderRes.data() == null) {
                throw new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı: " + request.orderNumber());
            }
            var order = orderRes.data();

            if (Boolean.TRUE.equals(request.saveCard()) && request.savedCardId() == null) {
                kartiKaydet(userId, request, card);
            }

            var iyzicoRequest = iyzicoIstegiOlustur(request, card, conversationId, callbackToken, userEmail, order);
            var iyzicoPayment = ThreedsInitialize.create(iyzicoRequest, iyzicoOptions);

            savedPayment.setAmount(iyzicoRequest.getPrice());

            if ("success".equalsIgnoreCase(iyzicoPayment.getStatus())) {
                if (iyzicoPayment.getHtmlContent() != null) {
                    savedPayment.setStatus(VedatPaymentStatus.WAITING_3DS);
                    savedPayment.setHtmlContent(iyzicoPayment.getHtmlContent());
                    paymentRepository.save(savedPayment);
                    return odemeResponseOlustur(savedPayment, iyzicoPayment.getHtmlContent());
                } else {
                    odemeBasarisiz(savedPayment, "3DS HTML içeriği alınamadı");
                }
            } else {
                odemeBasarisiz(savedPayment, iyzicoPayment.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("Iyzico ödeme hatası: orderNumber={}", request.orderNumber(), e);
            odemeBasarisiz(savedPayment, "Ödeme servisi hatası: " + e.getMessage());
        }

        return odemeResponseOlustur(savedPayment, null);
    }

    @Override
    @Transactional
    public VedatPaymentResponse callback3DS(String callbackToken, String iyzicoToken, String iyzicoPaymentId, String conversationData, String mdStatus, String status) {
        // Log incoming callback for debugging
        log.info("3DS Callback received - Token: {}, mdStatus: {}, status: {}, paymentId: {}", 
                 callbackToken, mdStatus, status, iyzicoPaymentId);
        
        var payment = paymentRepository.findByCallbackToken(callbackToken)
                .orElseThrow(() -> {
                    log.error("Callback received for unknown token: {}", callbackToken);
                    return new VedatNotFoundException(VedatErrorCode.PAYMENT_NOT_FOUND, "Ödeme bulunamadı");
                });

        // Vedat: mdStatus kontrolü. 1 dışında bir değer 3DS doğrulamasının başarısız olduğu anlamına gelir.
        if (mdStatus != null && !"1".equals(mdStatus)) {
            String hataMesaji = switch (mdStatus) {
                case "0" -> "3-D Secure imzası geçersiz veya onaylanmadı.";
                case "2" -> "Kart sahibi veya bankası 3-D Secure sistemine kayıtlı değil.";
                case "3" -> "Kartın bankası 3-D Secure sistemine kayıtlı değil.";
                case "4" -> "Doğrulama yapılamıyor (Sistem hatası).";
                case "5" -> "Doğrulama başarısız (Şifre yanlış vb.).";
                case "6" -> "3-D Secure hatası.";
                case "7" -> "Sistem hatası.";
                case "8" -> "3-D Secure servislerine ulaşılamıyor.";
                default -> "3D Secure doğrulama hatası (Kod: " + mdStatus + ")";
            };
            odemeBasarisiz(payment, hataMesaji);
            return odemeResponseOlustur(payment, null);
        }

        if ("failure".equalsIgnoreCase(status)) {
            odemeBasarisiz(payment, "İyzico ödeme onayı başarısız.");
            return odemeResponseOlustur(payment, null);
        }

        boolean guncellendi = false;
        if (iyzicoToken != null && !iyzicoToken.isBlank()) {
            payment.setIyzicoToken(iyzicoToken);
            guncellendi = true;
        }
        if (iyzicoPaymentId != null && !iyzicoPaymentId.isBlank()) {
            payment.setIyzicoPaymentId(iyzicoPaymentId);
            guncellendi = true;
        }
        if (guncellendi) {
            paymentRepository.save(payment);
        }

        if (payment.getStatus() != VedatPaymentStatus.WAITING_3DS) {
            return odemeResponseOlustur(payment, null);
        }

        String finalPaymentId = null;
        try {
            var threedsRequest = new CreateThreedsPaymentRequest();
            threedsRequest.setLocale(com.iyzipay.model.Locale.TR.getValue());
            threedsRequest.setConversationId(payment.getIyzicoConversationId());
            finalPaymentId = payment.getIyzicoPaymentId() != null
                    ? payment.getIyzicoPaymentId()
                    : payment.getIyzicoToken();

            if (finalPaymentId == null) {
                odemeBasarisiz(payment, "Iyzico token veya paymentId eksik");
                return odemeResponseOlustur(payment, null);
            }

            threedsRequest.setPaymentId(finalPaymentId);
            if (conversationData != null && !conversationData.isBlank()) {
                threedsRequest.setConversationData(conversationData);
            }
            var result = ThreedsPayment.create(threedsRequest, iyzicoOptions);

            if ("success".equalsIgnoreCase(result.getStatus())) {
                odemeBasarili(payment, result.getPaymentId());
            } else {
                odemeBasarisiz(payment, result.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("3DS callback hatası: callbackToken={}, paymentId={}, conversationData={}", callbackToken, finalPaymentId, conversationData, e);
            log.error("Exception details: {}", e.getMessage(), e);
            odemeBasarisiz(payment, "3DS doğrulama hatası: " + e.getMessage());
        }

        // Return payment status to display in HTML that communicates with frontend
        var result = odemeResponseOlustur(payment, null);
        log.info("3DS Callback completed - Status: {}", result.status());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public String get3DSHtml(String token) {
        var payment = paymentRepository.findByCallbackToken(token)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PAYMENT_NOT_FOUND, "Ödeme bulunamadı"));

        if (payment.getStatus() != VedatPaymentStatus.WAITING_3DS || payment.getHtmlContent() == null) {
            throw new VedatBusinessException(VedatErrorCode.PAYMENT_FAILED, "3DS sayfası bulunamadı veya geçersiz durumda");
        }

        try {
            // Iyzico 3DS API'si, yönlendirme yapılacak HTML içeriğini Base64 formatında gönderir.
            // İframe'de sorunsuz çalışması için bunu çözerek (decode) döndürmeliyiz.
            byte[] decodedBytes = Base64.getDecoder().decode(payment.getHtmlContent());
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            // Eğer dönen değer Base64 formatında değilse olduğu gibi dön.
            return payment.getHtmlContent();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public VedatPaymentResponse siparisBul(String orderNumber) {
        var payment = paymentRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PAYMENT_NOT_FOUND, "Ödeme bulunamadı: " + orderNumber));
        return odemeResponseOlustur(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VedatPaymentResponse> kullanicininOdemeleri(Long userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(p -> odemeResponseOlustur(p, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VedatSavedPaymentCardResponse> kayitliKartlar(Long userId) {
        return savedCardRepository.findByUserIdOrderByDefaultCardDescCreatedAtDesc(userId)
                .stream()
                .map(this::kayitliKartResponseOlustur)
                .toList();
    }

    @Override
    @Transactional
    public void kayitliKartSil(Long userId, Long cardId) {
        var card = savedCardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PAYMENT_NOT_FOUND, "Kayıtlı kart bulunamadı"));
        savedCardRepository.delete(card);
    }

    private void odemeBasarili(VedatPayment payment, String iyzicoPaymentId) {
        payment.setIyzicoPaymentId(iyzicoPaymentId);
        payment.setStatus(VedatPaymentStatus.SUCCESS);
        paymentRepository.save(payment);

        orderFeignClient.odemeOnaylandi(payment.getOrderNumber());

        // Vedat: Outbox Pattern — transactional outbox'a yaz, doğrudan publish değil.
        var payload = new PaymentCompletedPayload(payment.getId(), parseLongOrNull(payment.getOrderNumber()), payment.getUserId(),
                null, payment.getAmount(), "IYZICO");
        var envelope = VedatEventEnvelope.of(VedatEventTypes.PAYMENT_COMPLETED, MDC.get("correlationId"), payload);
        outboxService.outboxaKaydet(VedatEventTypes.PAYMENT_COMPLETED, "PAYMENT",
                String.valueOf(payment.getId()), envelope);

        log.info("Ödeme başarılı: orderNumber={}, paymentId={}", payment.getOrderNumber(), iyzicoPaymentId);
    }

    private void odemeBasarisiz(VedatPayment payment, String neden) {
        payment.setStatus(VedatPaymentStatus.FAILED);
        payment.setFailureReason(neden);
        paymentRepository.save(payment);

        orderFeignClient.odemeBasarisiz(payment.getOrderNumber(), neden != null ? neden : "Ödeme başarısız");

        // Vedat: Outbox Pattern — transactional outbox'a yaz.
        var payload = new PaymentFailedPayload(parseLongOrNull(payment.getOrderNumber()), payment.getUserId(), null, neden);
        var envelope = VedatEventEnvelope.of(VedatEventTypes.PAYMENT_FAILED, MDC.get("correlationId"), payload);
        outboxService.outboxaKaydet(VedatEventTypes.PAYMENT_FAILED, "PAYMENT",
                String.valueOf(payment.getId()), envelope);

        log.info("Ödeme başarısız: orderNumber={}, neden={}", payment.getOrderNumber(), neden);
    }

    private CardBilgisi kartBilgileriniHazirla(Long userId, VedatPaymentRequest request) {
        if (request.savedCardId() != null) {
            var savedCard = savedCardRepository.findByIdAndUserId(request.savedCardId(), userId)
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PAYMENT_NOT_FOUND, "Kayıtlı kart bulunamadı"));
            return new CardBilgisi(
                    savedCard.getCardHolderName(),
                    cardEncryptionService.decrypt(savedCard.getEncryptedCardNumber()),
                    savedCard.getExpireMonth(),
                    savedCard.getExpireYear(),
                    request.cvc()
            );
        }

        if (!StringUtils.hasText(request.cardHolderName())
                || !StringUtils.hasText(request.cardNumber())
                || !StringUtils.hasText(request.expireMonth())
                || !StringUtils.hasText(request.expireYear())) {
            throw new VedatBusinessException(VedatErrorCode.PAYMENT_FAILED, "Kart bilgileri eksik");
        }

        var cardNumber = request.cardNumber().replaceAll("\\s", "");
        if (!cardNumber.matches("\\d{16}")) {
            throw new VedatBusinessException(VedatErrorCode.PAYMENT_FAILED, "Kart numarası 16 haneli olmalıdır");
        }

        return new CardBilgisi(
                request.cardHolderName(),
                cardNumber,
                request.expireMonth(),
                request.expireYear(),
                request.cvc()
        );
    }

    private void kartiKaydet(Long userId, VedatPaymentRequest request, CardBilgisi card) {
        if (!StringUtils.hasText(request.cardAlias())) {
            throw new VedatBusinessException(VedatErrorCode.PAYMENT_FAILED, "Kart ismi gerekli");
        }

        var alias = request.cardAlias().trim();
        if (savedCardRepository.existsByUserIdAndAliasIgnoreCase(userId, alias)) {
            throw new VedatBusinessException(VedatErrorCode.PAYMENT_FAILED, "Bu isimde kayıtlı kartınız var");
        }

        savedCardRepository.save(VedatSavedPaymentCard.builder()
                .userId(userId)
                .alias(alias)
                .cardHolderName(card.cardHolderName())
                .encryptedCardNumber(cardEncryptionService.encrypt(card.cardNumber()))
                .expireMonth(card.expireMonth())
                .expireYear(card.expireYear())
                .cardBrand(kartMarkasi(card.cardNumber()))
                .lastFour(card.cardNumber().substring(card.cardNumber().length() - 4))
                .defaultCard(savedCardRepository.findByUserIdOrderByDefaultCardDescCreatedAtDesc(userId).isEmpty())
                .build());
    }

    private CreatePaymentRequest iyzicoIstegiOlustur(VedatPaymentRequest request,
                                                      CardBilgisi card,
                                                      String conversationId,
                                                      String callbackToken,
                                                      String userEmail,
                                                      tr.com.vedatayaz.ecommerce.payment.feign.dto.VedatOrderInternalResponse order) {
        var totalAmount = order.totalAmount();

        var iyzicoRequest = new CreatePaymentRequest();
        iyzicoRequest.setLocale(com.iyzipay.model.Locale.TR.getValue());
        iyzicoRequest.setConversationId(conversationId);
        iyzicoRequest.setPrice(totalAmount);
        iyzicoRequest.setPaidPrice(totalAmount);
        iyzicoRequest.setCurrency(Currency.TRY.name());
        iyzicoRequest.setInstallment(1);
        iyzicoRequest.setPaymentChannel(PaymentChannel.WEB.name());
        iyzicoRequest.setPaymentGroup(PaymentGroup.PRODUCT.name());
        iyzicoRequest.setCallbackUrl(callbackBaseUrl + "/api/payment/callback/" + callbackToken);

        var paymentCard = new PaymentCard();
        paymentCard.setCardHolderName(card.cardHolderName());
        paymentCard.setCardNumber(card.cardNumber());
        paymentCard.setExpireMonth(card.expireMonth());
        paymentCard.setExpireYear(card.expireYear());
        paymentCard.setCvc(card.cvc());
        paymentCard.setRegisterCard(0);
        iyzicoRequest.setPaymentCard(paymentCard);

        // Gerçek alıcı bilgileri siparişten alınıyor
        String fullName = org.springframework.util.StringUtils.hasText(order.shippingFullName()) ? order.shippingFullName() : "Müşteri";
        String[] nameParts = fullName.trim().split("\\s+", 2);
        String firstName = nameParts[0];
        String lastName  = nameParts.length > 1 ? nameParts[1] : firstName;
        String phone     = org.springframework.util.StringUtils.hasText(order.shippingPhone()) ? order.shippingPhone() : "+905000000000";
        String city      = org.springframework.util.StringUtils.hasText(order.shippingCity()) ? order.shippingCity() : "Istanbul";
        String addressLine = org.springframework.util.StringUtils.hasText(order.shippingAddressLine()) ? order.shippingAddressLine() : "Türkiye";
        String buyerEmail = userEmail;

        var buyer = new Buyer();
        buyer.setId(String.valueOf(conversationId.hashCode() & Integer.MAX_VALUE));
        buyer.setName(firstName);
        buyer.setSurname(lastName);
        buyer.setGsmNumber(phone.replaceAll("[^+\\d]", ""));
        buyer.setEmail(buyerEmail);
        // Iyzico sandbox için sabit TC kimlik numarası — canlıda kullanıcı profilinden alınmalı
        buyer.setIdentityNumber("74300864791");
        buyer.setRegistrationAddress(addressLine);
        buyer.setIp("85.34.78.112");
        buyer.setCity(city);
        buyer.setCountry("Turkey");
        iyzicoRequest.setBuyer(buyer);

        var shippingAddress = new Address();
        shippingAddress.setContactName(fullName);
        shippingAddress.setCity(city);
        shippingAddress.setCountry("Turkey");
        shippingAddress.setAddress(addressLine);
        iyzicoRequest.setShippingAddress(shippingAddress);
        iyzicoRequest.setBillingAddress(shippingAddress);

        // Sipariş kalemlerini basket'e ekle
        var basketItems = new ArrayList<BasketItem>();
        if (order.items() != null && !order.items().isEmpty()) {
            for (var item : order.items()) {
                var bi = new BasketItem();
                bi.setId(String.valueOf(item.productId()));
                bi.setName(item.productName() != null ? item.productName() : "Ürün");
                bi.setCategory1("Genel");
                bi.setItemType(BasketItemType.PHYSICAL.name());
                bi.setPrice(item.unitPrice().multiply(java.math.BigDecimal.valueOf(item.quantity())));
                basketItems.add(bi);
            }
        } else {
            var basketItem = new BasketItem();
            basketItem.setId(request.orderNumber());
            basketItem.setName("Sipariş: " + request.orderNumber());
            basketItem.setCategory1("Genel");
            basketItem.setItemType(BasketItemType.PHYSICAL.name());
            basketItem.setPrice(totalAmount);
            basketItems.add(basketItem);
        }
        iyzicoRequest.setBasketItems(basketItems);

        return iyzicoRequest;
    }

    private VedatPaymentResponse odemeResponseOlustur(VedatPayment payment, String htmlContent) {
        return new VedatPaymentResponse(
                payment.getId(),
                payment.getOrderNumber(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getCurrency(),
                htmlContent,
                payment.getCallbackToken(),
                payment.getIyzicoPaymentId(),
                payment.getFailureReason(),
                payment.getCreatedAt()
        );
    }

    private VedatSavedPaymentCardResponse kayitliKartResponseOlustur(VedatSavedPaymentCard card) {
        return new VedatSavedPaymentCardResponse(
                card.getId(),
                card.getAlias(),
                card.getCardHolderName(),
                "**** **** **** " + card.getLastFour(),
                card.getExpireMonth(),
                card.getExpireYear(),
                card.getCardBrand(),
                card.isDefaultCard(),
                card.getCreatedAt()
        );
    }

    private String kartMarkasi(String cardNumber) {
        if (cardNumber.startsWith("4")) {
            return "Visa";
        }
        if (cardNumber.startsWith("5")) {
            return "Mastercard";
        }
        if (cardNumber.startsWith("3")) {
            return "Amex";
        }
        return "Kart";
    }

    private record CardBilgisi(
            String cardHolderName,
            String cardNumber,
            String expireMonth,
            String expireYear,
            String cvc
    ) {}

    private Long parseLongOrNull(String val) {
        if (val == null) return null;
        try {
            return Long.parseLong(val.replaceAll("\\D", ""));
        } catch (Exception e) {
            return null;
        }
    }
}
