package tr.com.vedatayaz.ecommerce.inventory.diagnostic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.inventory.outbox.VedatOutboxEvent;
import tr.com.vedatayaz.ecommerce.inventory.outbox.VedatOutboxEventRepository;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransaction;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransactionRepository;

import java.util.List;
import java.util.Map;

/**
 * Vedat: Inventory servisinin AI Copilot için diagnostic verilerini sağlayan servis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatInventoryDiagnosticService {

    private final VedatInventoryTransactionRepository transactionRepo;
    private final VedatOutboxEventRepository outboxRepo;

    @Transactional(readOnly = true)
    public Map<String, Object> getInventoryDiagnostic(String orderId) {
        Long orderIdLong = null;
        try {
            orderIdLong = Long.parseLong(orderId);
        } catch (NumberFormatException e) {
            return null; // UUID if used, but orderId is Long in this project
        }

        List<VedatInventoryTransaction> txs = transactionRepo.findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(
                "ORDER", orderIdLong, PageRequest.of(0, 100)).getContent();

        if (txs.isEmpty()) return null;

        String reservationStatus = determineReservationStatus(txs);

        var transactionsMapped = txs.stream().map(t -> Map.of(
                "transactionType", t.getType().name(),
                "productId",       t.getProductId(),
                "quantity",        t.getQuantity(),
                "createdAt",       t.getCreatedAt()
        )).toList();

        var reservationsMapped = txs.stream()
                .filter(t -> "RESERVE".equals(t.getType().name()))
                .map(t -> Map.of(
                        "productId",        t.getProductId(),
                        "productName",      "Product-" + t.getProductId(),
                        "reservedQuantity", t.getQuantity(),
                        "status",           "RESERVED"
                )).toList();

        return Map.of(
                "orderId",           orderId,
                "reservationStatus", reservationStatus,
                "reservations",      reservationsMapped,
                "transactions",      transactionsMapped
        );
    }

    private String determineReservationStatus(List<VedatInventoryTransaction> txs) {
        boolean hasReserve = txs.stream().anyMatch(t -> "RESERVE".equals(t.getType().name()));
        boolean hasRelease = txs.stream().anyMatch(t -> "RELEASE".equals(t.getType().name()) || "RELEASE_RESERVATION".equals(t.getType().name()));
        boolean hasCommit  = txs.stream().anyMatch(t -> "COMMIT".equals(t.getType().name()) || "COMMIT_RESERVATION".equals(t.getType().name()));

        if (hasRelease) return "RELEASED";
        if (hasCommit)  return "COMMITTED";
        if (hasReserve) return "RESERVED";
        return "UNKNOWN";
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
                "serviceName",   "inventory-service",
                "correlationId", correlationId,
                "events",        mapped
        );
    }
}
