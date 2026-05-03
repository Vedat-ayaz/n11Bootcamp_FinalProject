package tr.com.vedatayaz.ecommerce.order.diagnostic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.outbox.VedatOutboxEvent;
import tr.com.vedatayaz.ecommerce.order.outbox.VedatOutboxEventRepository;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderRepository;

import java.util.List;
import java.util.Map;

/**
 * Vedat: AI Copilot için internal diagnostic endpoint.
 * Sadece X-Internal-Service: ai-copilot header ile erişilebilir.
 * Gateway'e AÇILMAZ — iç ağa özeldir.
 */
@Slf4j
@RestController
@RequestMapping("/internal/diagnostic")
@RequiredArgsConstructor
public class VedatOrderDiagnosticController {

    private final VedatOrderRepository orderRepo;
    private final VedatOutboxEventRepository outboxRepo;

    @org.springframework.beans.factory.annotation.Value("${vedat.internal.secret:vedat-internal-secret-dev}")
    private String internalSecret;

    private void validateSecret(String secret) {
        if (!internalSecret.equals(secret)) {
            throw new org.springframework.security.access.AccessDeniedException("Invalid internal secret");
        }
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrderDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @PathVariable String orderId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot order diagnostic isteği orderId={}", orderId);
        var opt = orderRepo.findById(Long.parseLong(orderId));
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        VedatOrder order = opt.get();

        return ResponseEntity.ok(Map.of(
                "orderId",      order.getId().toString(),
                "orderNumber",  order.getOrderNumber(),
                "status",       order.getStatus().name(),
                "userId",       order.getUserId(),
                "userEmail",    order.getUserEmail(),
                "totalAmount",  order.getTotalAmount(),
                "createdAt",    order.getCreatedAt(),
                "updatedAt",    order.getUpdatedAt(),
                "cancelledReason", order.getCancelledReason() != null ? order.getCancelledReason() : "",
                "itemCount",    order.getItems().size()
        ));
    }

    @GetMapping("/outbox")
    public ResponseEntity<?> getOutboxDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestParam String correlationId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot outbox diagnostic correlationId={}", correlationId);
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
                "publishedAt",  e.getPublishedAt()
        )).toList();

        return ResponseEntity.ok(Map.of(
                "serviceName",   "order-service",
                "correlationId", correlationId,
                "events",        mapped
        ));
    }
}
