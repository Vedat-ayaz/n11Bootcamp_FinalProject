package tr.com.vedatayaz.ecommerce.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.OrderCreatedPayload;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.order.dto.VedatCreateOrderRequest;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderItem;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatus;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatusHistory;
import tr.com.vedatayaz.ecommerce.order.feign.VedatCartFeignClient;
import tr.com.vedatayaz.ecommerce.order.feign.VedatProductFeignClient;
import tr.com.vedatayaz.ecommerce.order.feign.dto.VedatCartResponse;
import tr.com.vedatayaz.ecommerce.order.feign.dto.VedatStockReservationRequest;
import tr.com.vedatayaz.ecommerce.order.mapper.VedatOrderMapper;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderRepository;
import tr.com.vedatayaz.ecommerce.order.outbox.VedatOutboxService;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderStatusHistoryRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VedatOrderServiceImpl implements VedatOrderService {

    private final VedatOrderRepository orderRepository;
    private final VedatOrderStatusHistoryRepository historyRepository;
    private final VedatCartFeignClient cartFeignClient;
    private final VedatProductFeignClient productFeignClient;
    private final tr.com.vedatayaz.ecommerce.order.commission.VedatCommissionService commissionService;
    private final VedatOrderMapper orderMapper;
    private final VedatOutboxService outboxService;

    @Override
    @Transactional
    public VedatOrderResponse siparisOlustur(Long userId, String userEmail, VedatCreateOrderRequest request) {
        var cartResponse = cartFeignClient.sepetimiBul();
        VedatCartResponse cart = cartResponse.data();

        if (cart == null || cart.bos()) {
            throw new VedatBusinessException(VedatErrorCode.CART_EMPTY, "Sepet boş");
        }

        String orderNumber = siparisNumarasiUret();
        var shippingAddr = request.shippingAddress();

        var order = VedatOrder.builder()
                .orderNumber(orderNumber)
                .userId(userId)
                .userEmail(userEmail)
                .couponCode(cart.appliedCouponCode())
                .subtotal(cart.subtotal())
                .discountAmount(cart.discountAmount() != null ? cart.discountAmount() : BigDecimal.ZERO)
                .totalAmount(cart.totalAmount())
                .shippingFee(BigDecimal.ZERO)
                .notes(request.notes())
                .shippingFullName(shippingAddr.fullName())
                .shippingPhone(shippingAddr.phone())
                .shippingAddressLine(shippingAddr.addressLine())
                .shippingCity(shippingAddr.city())
                .shippingDistrict(shippingAddr.district())
                .shippingZipCode(shippingAddr.zipCode())
                .build();

        var cartItems = cart.items();
        List<Long> productIds = cartItems.stream().map(tr.com.vedatayaz.ecommerce.order.feign.dto.VedatCartItemResponse::productId).toList();
        var productsRes = productFeignClient.getByIds(productIds);
        var productsMap = productsRes.data().stream()
                .collect(java.util.stream.Collectors.toMap(tr.com.vedatayaz.ecommerce.order.feign.dto.VedatProductInternalResponse::id, java.util.function.Function.identity()));

        cartItems.forEach(cartItem -> {
            var productInfo = productsMap.get(cartItem.productId());
            var item = VedatOrderItem.builder()
                    .productId(cartItem.productId())
                    .productName(cartItem.productName())
                    .productSku(cartItem.productSlug())
                    .unitPrice(cartItem.unitPrice())
                    .quantity(cartItem.quantity())
                    .totalPrice(cartItem.totalPrice())
                    .sellerId(productInfo != null ? productInfo.sellerId() : null)
                    .commissionRate(productInfo != null ? productInfo.commissionRate() : null)
                    .build();
            order.kalemEkle(item);
        });

        var savedOrder = orderRepository.save(order);
        productFeignClient.stokRezerveEt(stokRezervasyonRequesti(savedOrder));

        tarihceKaydet(savedOrder.getId(), null, VedatOrderStatus.PENDING_PAYMENT, "Sipariş oluşturuldu", userEmail);

        cartFeignClient.sepetiBosalt();

        var payloadItems = savedOrder.getItems().stream()
                .map(i -> new OrderCreatedPayload.OrderItemSnapshot(i.getProductId(), i.getProductName(), i.getQuantity(), i.getUnitPrice()))
                .toList();

        // Vedat: Outbox Pattern — direct publish yerine outbox tablosuna yaz.
        // Aynı TX'de commit olur → "dual write" problemi ortadan kalkar.
        var payload = new OrderCreatedPayload(savedOrder.getId(), orderNumber, userId, userEmail, savedOrder.getTotalAmount(), payloadItems);
        var envelope = VedatEventEnvelope.of(VedatEventTypes.ORDER_CREATED, MDC.get("correlationId"), payload);
        outboxService.outboxaKaydet(VedatEventTypes.ORDER_CREATED, "ORDER",
                String.valueOf(savedOrder.getId()), envelope);

        log.info("Sipariş oluşturuldu: orderNumber={}, userId={}, total={}", orderNumber, userId, savedOrder.getTotalAmount());
        return orderMapper.sipariseCevir(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public VedatPagedResponse<VedatOrderResponse> siparislerim(Long userId, Pageable pageable) {
        Page<VedatOrder> page = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        var content = page.getContent().stream().map(orderMapper::sipariseCevir).toList();
        return new VedatPagedResponse<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Override
    @Transactional(readOnly = true)
    public VedatOrderResponse siparisDetay(Long orderId, Long userId) {
        var order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı"));
        return orderMapper.sipariseCevir(order);
    }

    @Override
    @Transactional(readOnly = true)
    public VedatOrderResponse siparisBul(String orderNumber) {
        var order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı: " + orderNumber));
        return orderMapper.sipariseCevir(order);
    }

    @Override
    @Transactional
    public void odemeOnaylandi(String orderNumber) {
        var order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı: " + orderNumber));

        if (!order.odemeOnayiIcinGecerli()) {
            log.warn("Ödeme onayı için geçersiz durum: orderNumber={}, status={}", orderNumber, order.getStatus());
            return;
        }

        var eskiDurum = order.getStatus();
        order.durumuGuncelle(VedatOrderStatus.CONFIRMED, null);
        orderRepository.save(order);

        productFeignClient.rezervasyonuSatisaCevir(stokRezervasyonRequesti(order));
        
        // Vedat: Satıcı komisyonlarını oluştur ve onayla
        var commissionItems = order.getItems().stream()
                .map(i -> new tr.com.vedatayaz.ecommerce.order.commission.VedatCommissionService.CommissionItemDto(
                        i.getId(), i.getSellerId(), i.getProductId(), i.getTotalPrice(), i.getCommissionRate()))
                .toList();
        commissionService.komisyonlariOlustur(order.getId(), commissionItems);
        commissionService.komisyonlariOnayla(order.getId());

        tarihceKaydet(order.getId(), eskiDurum, VedatOrderStatus.CONFIRMED, "Ödeme başarılı", "system");

        log.info("Sipariş onaylandı: orderNumber={}", orderNumber);
    }

    @Override
    @Transactional
    public void odemeBasarisiz(String orderNumber, String neden) {
        var order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı: " + orderNumber));

        if (!order.odemeOnayiIcinGecerli()) return;

        var eskiDurum = order.getStatus();
        order.durumuGuncelle(VedatOrderStatus.PAYMENT_FAILED, neden);
        orderRepository.save(order);

        productFeignClient.rezervasyonuSerbestBirak(stokRezervasyonRequesti(order));
        tarihceKaydet(order.getId(), eskiDurum, VedatOrderStatus.PAYMENT_FAILED, neden, "system");

        log.info("Ödeme başarısız: orderNumber={}, neden={}", orderNumber, neden);
    }

    @Override
    @Transactional
    public void siparisIptal(Long orderId, Long userId, String neden) {
        var order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı"));

        if (!order.iptalEdileblir()) {
            throw new VedatBusinessException(VedatErrorCode.ORDER_CANCEL_NOT_ALLOWED, "Bu sipariş iptal edilemez");
        }

        var eskiDurum = order.getStatus();
        order.durumuGuncelle(VedatOrderStatus.CANCELLED, neden);
        orderRepository.save(order);

        if (eskiDurum == VedatOrderStatus.PENDING_PAYMENT || eskiDurum == VedatOrderStatus.PAYMENT_PROCESSING) {
            productFeignClient.rezervasyonuSerbestBirak(stokRezervasyonRequesti(order));
        }

        tarihceKaydet(orderId, eskiDurum, VedatOrderStatus.CANCELLED, neden, order.getUserEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public VedatPagedResponse<VedatOrderResponse> tumSiparisler(String status, Pageable pageable) {
        Page<VedatOrder> page = (status != null && !status.isBlank())
                ? orderRepository.findByStatusOrderByCreatedAtDesc(VedatOrderStatus.valueOf(status), pageable)
                : orderRepository.findAll(pageable);
        var content = page.getContent().stream().map(orderMapper::sipariseCevir).toList();
        return new VedatPagedResponse<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Override
    @Transactional
    public void adminDurumGuncelle(Long orderId, String yeniDurum, String neden, String changedBy) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı"));

        var yeniStatus = VedatOrderStatus.valueOf(yeniDurum);
        var eskiDurum = order.getStatus();
        order.durumuGuncelle(yeniStatus, neden);
        orderRepository.save(order);

        tarihceKaydet(orderId, eskiDurum, yeniStatus, neden, changedBy);
        log.info("Admin sipariş durumu güncelledi: orderId={}, {} -> {}", orderId, eskiDurum, yeniStatus);
    }

    @Scheduled(fixedDelayString = "PT10M")
    @Transactional
    public void zamanAsimindakiSiparisleriIptalEt() {
        var sinirZamani = Instant.now().minus(30, ChronoUnit.MINUTES);
        var eskiSiparisler = orderRepository.zamanAsimindakiSiparisler(VedatOrderStatus.PENDING_PAYMENT, sinirZamani);

        eskiSiparisler.forEach(order -> {
            order.durumuGuncelle(VedatOrderStatus.CANCELLED, "Ödeme zaman aşımı");
            productFeignClient.rezervasyonuSerbestBirak(stokRezervasyonRequesti(order));
            tarihceKaydet(order.getId(), VedatOrderStatus.PENDING_PAYMENT, VedatOrderStatus.CANCELLED, "Ödeme zaman aşımı", "system");
            log.info("Zaman aşımı nedeniyle iptal: orderNumber={}", order.getOrderNumber());
        });

        if (!eskiSiparisler.isEmpty()) {
            orderRepository.saveAll(eskiSiparisler);
        }
    }

    private void tarihceKaydet(Long orderId, VedatOrderStatus from, VedatOrderStatus to, String neden, String changedBy) {
        historyRepository.save(VedatOrderStatusHistory.builder()
                .orderId(orderId)
                .fromStatus(from)
                .toStatus(to)
                .reason(neden)
                .changedBy(changedBy)
                .build());
    }

    private VedatStockReservationRequest stokRezervasyonRequesti(VedatOrder order) {
        var kalemler = order.getItems().stream()
                .map(i -> new VedatStockReservationRequest.Kalem(i.getProductId(), i.getQuantity()))
                .toList();
        return new VedatStockReservationRequest(order.getId(), kalemler);
    }

    private String siparisNumarasiUret() {
        return "VDT-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
