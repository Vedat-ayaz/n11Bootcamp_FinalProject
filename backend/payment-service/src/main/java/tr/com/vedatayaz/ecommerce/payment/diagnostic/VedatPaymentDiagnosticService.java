package tr.com.vedatayaz.ecommerce.payment.diagnostic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPayment;
import tr.com.vedatayaz.ecommerce.payment.outbox.VedatOutboxEvent;
import tr.com.vedatayaz.ecommerce.payment.outbox.VedatOutboxEventRepository;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatPaymentRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Vedat: Payment servisinin AI Copilot için diagnostic verilerini sağlayan servis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatPaymentDiagnosticService {

    private final VedatPaymentRepository paymentRepo;
    private final VedatOutboxEventRepository outboxRepo;

    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentDiagnostic(String paymentId) {
        var opt = paymentRepo.findById(Long.parseLong(paymentId));
        return opt.map(this::mapPayment).orElse(null);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentDiagnosticByOrder(String orderId) {
        var opt = paymentRepo.findByOrderNumber(orderId);
        return opt.map(this::mapPayment).orElse(null);
    }

    private Map<String, Object> mapPayment(VedatPayment payment) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("paymentId",            payment.getId().toString());
        map.put("orderId",              payment.getOrderNumber());
        map.put("status",               payment.getStatus().name());
        map.put("iyzicoConversationId", payment.getIyzicoConversationId() != null ? payment.getIyzicoConversationId() : "");
        map.put("iyzicoPaymentId",      payment.getIyzicoPaymentId() != null ? payment.getIyzicoPaymentId() : "");
        map.put("paidPrice",            payment.getAmount());
        map.put("attemptCount",         1); // Basitleştirilmiş
        map.put("reconciled",           false);
        map.put("failureReason",        payment.getIyzicoErrorMessage() != null ? payment.getIyzicoErrorMessage() : "");
        map.put("createdAt",            payment.getCreatedAt() != null ? payment.getCreatedAt().toString() : "");
        map.put("updatedAt",            payment.getUpdatedAt() != null ? payment.getUpdatedAt().toString() : "");
        return map;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOutboxDiagnostic(String correlationId) {
        List<VedatOutboxEvent> events = outboxRepo.findByCorrelationId(correlationId);
        var mapped = events.stream().map(e -> Map.of(
                "id",           e.getId(),
                "eventType",    e.getEventType(),
                "status",       e.getStatus().name(),
                "retryCount",   e.getRetryCount(),
                "maxRetries",   e.getMaxRetries(),
                "aggregateId",  e.getAggregateId(),
                "aggregateType",e.getAggregateType(),
                "errorMessage", e.getErrorMessage() != null ? e.getErrorMessage() : "",
                "createdAt",    e.getCreatedAt(),
                "publishedAt",  e.getPublishedAt() != null ? e.getPublishedAt() : ""
        )).toList();

        return Map.of(
                "serviceName",   "payment-service",
                "correlationId", correlationId,
                "events",        mapped
        );
    }
}
