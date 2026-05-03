package tr.com.vedatayaz.ecommerce.order.returns;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.ReturnStatus;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.ReturnApprovedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.ReturnRequestedPayload;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderItem;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatus;
import tr.com.vedatayaz.ecommerce.order.outbox.VedatOutboxService;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatReturnService {

    private final VedatReturnRepository returnRepository;
    private final VedatOrderRepository  orderRepository;
    private final VedatOutboxService    outboxService;

    @Transactional
    public VedatReturnResponse iadeKargoTalebi(Long userId, String userEmail,
                                                VedatReturnRequest request) {
        VedatOrder order = orderRepository.findByIdAndUserId(request.orderId(), userId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı"));

        if (order.getStatus() != VedatOrderStatus.DELIVERED) {
            throw new VedatBusinessException(VedatErrorCode.RETURN_NOT_ALLOWED,
                    "Yalnızca teslim edilmiş siparişler için ürün iadesi talep edilebilir");
        }

        VedatOrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(request.orderItemId()))
                .findFirst()
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.RESOURCE_NOT_FOUND, "Sipariş kalemi bulunamadı"));

        boolean aktifTalep = returnRepository.existsByOrderItemIdAndStatusIn(
                item.getId(),
                List.of(ReturnStatus.REQUESTED, ReturnStatus.APPROVED, ReturnStatus.PRODUCT_RECEIVED));
        if (aktifTalep) {
            throw new VedatBusinessException(VedatErrorCode.RETURN_NOT_ALLOWED,
                    "Bu ürün için aktif bir iade talebi zaten mevcut");
        }

        VedatReturn ret = VedatReturn.builder()
                .order(order)
                .orderNumber(order.getOrderNumber())
                .userId(userId)
                .orderItem(item)
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(request.quantity())
                .reason(request.reason())
                .description(request.description())
                .build();

        VedatReturn kaydedilen = returnRepository.save(ret);

        var payload = new ReturnRequestedPayload(
                kaydedilen.getId(), order.getId(), order.getOrderNumber(),
                userId, userEmail, item.getProductId(), item.getProductName(),
                request.quantity(), request.reason(), request.description());
        outboxService.outboxaKaydet(VedatEventTypes.RETURN_REQUESTED, "RETURN",
                String.valueOf(kaydedilen.getId()),
                VedatEventEnvelope.of(VedatEventTypes.RETURN_REQUESTED,
                        MDC.get("correlationId"), payload));

        log.info("Vedat: ürün iade talebi oluşturuldu - returnId={}, orderId={}",
                kaydedilen.getId(), order.getId());
        return returnResponseOlustur(kaydedilen);
    }

    @Transactional
    public VedatReturnResponse adminOnayla(Long returnId, String userEmail) {
        VedatReturn ret = returnRepository.findById(returnId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.RETURN_NOT_FOUND, "İade talebi bulunamadı"));

        if (!ret.onaylanabilirMi()) {
            throw new VedatBusinessException(VedatErrorCode.RETURN_NOT_ALLOWED,
                    "İade talebi zaten işlenmiş: " + ret.getStatus());
        }

        String kargoKodu = "VDT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String talimatlar = "Ürünü orijinal ambalajında " + kargoKodu + " referans koduyla " +
                "herhangi bir kargo firmasıyla gönderin.";

        ret.setStatus(ReturnStatus.APPROVED);
        ret.setReturnCargoCode(kargoKodu);
        ret.setReturnInstructions(talimatlar);
        ret.setApprovedAt(Instant.now());

        VedatReturn kaydedilen = returnRepository.save(ret);

        var payload = new ReturnApprovedPayload(
                returnId, ret.getOrder().getId(), ret.getOrderNumber(),
                ret.getUserId(), userEmail, kargoKodu, talimatlar);
        outboxService.outboxaKaydet(VedatEventTypes.RETURN_APPROVED, "RETURN",
                String.valueOf(returnId),
                VedatEventEnvelope.of(VedatEventTypes.RETURN_APPROVED,
                        MDC.get("correlationId"), payload));

        log.info("Vedat: ürün iadesi onaylandı - returnId={}, kargoKodu={}", returnId, kargoKodu);
        return returnResponseOlustur(kaydedilen);
    }

    @Transactional
    public VedatReturnResponse adminReddet(Long returnId, String redNedeni) {
        VedatReturn ret = returnRepository.findById(returnId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.RETURN_NOT_FOUND, "İade talebi bulunamadı"));

        ret.setStatus(ReturnStatus.REJECTED);
        ret.setRejectionReason(redNedeni);
        return returnResponseOlustur(returnRepository.save(ret));
    }

    @Transactional(readOnly = true)
    public List<VedatReturnResponse> kullanicininIadeleri(Long userId) {
        return returnRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::returnResponseOlustur).toList();
    }

    @Transactional(readOnly = true)
    public List<VedatReturnResponse> saticiIadeleri(Long sellerId) {
        return returnRepository.findBySellerIdOrderByCreatedAtDesc(sellerId)
                .stream().map(this::returnResponseOlustur).toList();
    }

    @Transactional(readOnly = true)
    public List<VedatReturnResponse> adminTumIadeler(ReturnStatus status) {
        List<VedatReturn> list = status != null
                ? returnRepository.findByStatus(status)
                : returnRepository.findAll();
        return list.stream().map(this::returnResponseOlustur).toList();
    }

    private VedatReturnResponse returnResponseOlustur(VedatReturn r) {
        return new VedatReturnResponse(r.getId(), r.getOrder().getId(), r.getOrderNumber(),
                r.getProductId(), r.getProductName(), r.getQuantity(),
                r.getStatus(), r.getReason(), r.getDescription(),
                r.getReturnCargoCode(), r.getReturnInstructions(),
                r.getRejectionReason(), r.getCreatedAt(), r.getApprovedAt());
    }
}
