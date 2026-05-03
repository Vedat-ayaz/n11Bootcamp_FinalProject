package tr.com.vedatayaz.ecommerce.order.refund;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.RefundCompletedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.RefundRequestedPayload;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatus;
import tr.com.vedatayaz.ecommerce.order.outbox.VedatOutboxService;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderRepository;

import java.time.Instant;
import java.util.List;

/**
 * Vedat: Para iadesi iş mantığı servisi.
 *
 * Kullanıcı, teslim edilmiş siparişi için iade talep eder.
 * Admin onayladıktan sonra Outbox aracılığıyla payment-service'e event gönderilir.
 * payment-service Iyzico iade API'sini çağırır ve REFUND_COMPLETED event'i yayar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatRefundService {

    private final VedatRefundRepository refundRepository;
    private final VedatOrderRepository  orderRepository;
    private final VedatOutboxService    outboxService;

    @Transactional
    public VedatRefundResponse iadetalepEt(Long userId, String userEmail,
                                            VedatRefundRequest request) {
        VedatOrder order = orderRepository.findByIdAndUserId(request.orderId(), userId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.ORDER_NOT_FOUND, "Sipariş bulunamadı"));

        // Sadece teslim edilmiş siparişler iade edilebilir
        if (order.getStatus() != VedatOrderStatus.DELIVERED) {
            throw new VedatBusinessException(VedatErrorCode.REFUND_NOT_ALLOWED,
                    "Yalnızca teslim edilmiş siparişler için iade talep edilebilir");
        }

        // Aktif iade talebi var mı?
        boolean mevcutIade = refundRepository.existsByOrderIdAndStatusIn(
                order.getId(),
                List.of(RefundStatus.REQUESTED, RefundStatus.APPROVED, RefundStatus.PROCESSING));
        if (mevcutIade) {
            throw new VedatBusinessException(VedatErrorCode.REFUND_ALREADY_EXISTS,
                    "Bu sipariş için aktif bir iade talebi zaten mevcut");
        }

        VedatRefund refund = VedatRefund.builder()
                .order(order)
                .orderNumber(order.getOrderNumber())
                .userId(userId)
                .refundAmount(request.refundAmount())
                .reason(request.reason())
                .description(request.description())
                .build();

        VedatRefund kaydedilen = refundRepository.save(refund);

        // Outbox aracılığıyla payment-service'e bildir
        var payload = new RefundRequestedPayload(
                kaydedilen.getId(), order.getId(), order.getOrderNumber(),
                userId, userEmail,
                null,   // iyzicoPaymentId ileride payment-service'den alınacak
                request.refundAmount(), "TRY", request.reason());
        outboxService.outboxaKaydet(VedatEventTypes.REFUND_REQUESTED, "REFUND",
                String.valueOf(kaydedilen.getId()),
                VedatEventEnvelope.of(VedatEventTypes.REFUND_REQUESTED,
                        MDC.get("correlationId"), payload));

        log.info("Vedat: iade talebi oluşturuldu - refundId={}, orderId={}, amount={}",
                kaydedilen.getId(), order.getId(), request.refundAmount());

        return iadeResponseOlustur(kaydedilen);
    }

    @Transactional
    public VedatRefundResponse adminOnayla(Long refundId, String adminEmail) {
        VedatRefund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.REFUND_NOT_FOUND, "İade talebi bulunamadı"));

        if (!refund.onaylanabilirMi()) {
            throw new VedatBusinessException(VedatErrorCode.REFUND_ALREADY_PROCESSED,
                    "İade talebi zaten işlenmiş: " + refund.getStatus());
        }

        refund.setStatus(RefundStatus.APPROVED);
        refund.setProcessedBy(adminEmail);
        refund.setProcessedAt(Instant.now());

        log.info("Vedat: iade onaylandı - refundId={}, admin={}", refundId, adminEmail);
        return iadeResponseOlustur(refundRepository.save(refund));
    }

    @Transactional
    public VedatRefundResponse adminReddet(Long refundId, String redNedeni, String adminEmail) {
        VedatRefund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.REFUND_NOT_FOUND, "İade talebi bulunamadı"));

        if (!refund.reddedilebilirMi()) {
            throw new VedatBusinessException(VedatErrorCode.REFUND_ALREADY_PROCESSED,
                    "İade talebi zaten işlenmiş: " + refund.getStatus());
        }

        refund.setStatus(RefundStatus.REJECTED);
        refund.setRejectionReason(redNedeni);
        refund.setProcessedBy(adminEmail);
        refund.setProcessedAt(Instant.now());

        log.info("Vedat: iade reddedildi - refundId={}, neden={}", refundId, redNedeni);
        return iadeResponseOlustur(refundRepository.save(refund));
    }

    /** payment-service'den gelen REFUND_COMPLETED event'i işlendiğinde çağrılır. */
    @Transactional
    public void iadeKapatToplamla(Long refundId, String iyzicoRefundId, String userEmail) {
        VedatRefund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new VedatNotFoundException(
                        VedatErrorCode.REFUND_NOT_FOUND, "İade talebi bulunamadı"));

        refund.setStatus(RefundStatus.COMPLETED);
        refund.setIyzicoRefundId(iyzicoRefundId);
        refund.setProcessedAt(Instant.now());
        refundRepository.save(refund);

        var payload = new RefundCompletedPayload(
                refundId, refund.getOrder().getId(), refund.getOrderNumber(),
                refund.getUserId(), userEmail, refund.getRefundAmount(),
                refund.getCurrency(), iyzicoRefundId, Instant.now());
        outboxService.outboxaKaydet(VedatEventTypes.REFUND_COMPLETED, "REFUND",
                String.valueOf(refundId),
                VedatEventEnvelope.of(VedatEventTypes.REFUND_COMPLETED,
                        MDC.get("correlationId"), payload));

        log.info("Vedat: iade tamamlandı - refundId={}, iyzicoRefundId={}", refundId, iyzicoRefundId);
    }

    @Transactional(readOnly = true)
    public List<VedatRefundResponse> kullanicininiadeleri(Long userId) {
        return refundRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::iadeResponseOlustur).toList();
    }

    @Transactional(readOnly = true)
    public List<VedatRefundResponse> adminTumIadeler(RefundStatus status) {
        List<VedatRefund> list = status != null
                ? refundRepository.findByStatus(status)
                : refundRepository.findAll();
        return list.stream().map(this::iadeResponseOlustur).toList();
    }

    private VedatRefundResponse iadeResponseOlustur(VedatRefund r) {
        return new VedatRefundResponse(r.getId(), r.getOrder().getId(), r.getOrderNumber(),
                r.getRefundAmount(), r.getCurrency(), r.getStatus(),
                r.getReason(), r.getDescription(), r.getRejectionReason(),
                r.getCreatedAt(), r.getProcessedAt());
    }
}
