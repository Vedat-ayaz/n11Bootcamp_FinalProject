package tr.com.vedatayaz.ecommerce.copilot.dto;

import java.time.Instant;
import java.util.List;

/**
 * Vedat: Diagnostic toplama sonuçlarını tek context'te tutan immutable yapı.
 * Rule engine bu context üzerinde çalışır.
 */
public record VedatIncidentContext(

        VedatIncidentType incidentType,

        /* ── Servis Diagnostics ── */
        OrderDiagnostic      order,
        PaymentDiagnostic    payment,
        InventoryDiagnostic  inventory,

        /* ── Observability ── */
        List<LogEntry>       logs,
        TraceDiagnostic      trace,

        /* ── Messaging ── */
        RabbitMqDiagnostic   rabbitmq,
        OutboxDiagnostic     orderOutbox,
        OutboxDiagnostic     paymentOutbox,
        OutboxDiagnostic     inventoryOutbox,

        /* ── Platform Health ── */
        ServiceHealthSnapshot health

) {
    /* ── Nested Diagnostic Records ──────────────────────────────── */

    public record OrderDiagnostic(
            String  orderId,
            String  orderNumber,
            String  status,
            Long    userId,
            String  userEmail,
            String  paymentId,
            String  correlationId,
            Instant createdAt,
            Instant updatedAt,
            List<OrderItem> items,
            List<StatusHistory> statusHistory,
            String  cancelledReason
    ) {}

    public record OrderItem(
            Long   productId,
            String productName,
            int    quantity,
            java.math.BigDecimal unitPrice
    ) {}

    public record StatusHistory(
            String  status,
            Instant changedAt,
            String  reason
    ) {}

    public record PaymentDiagnostic(
            String  paymentId,
            String  orderId,
            String  status,
            String  iyzicoConversationId,
            String  iyzicoPaymentId,
            java.math.BigDecimal paidPrice,
            int     attemptCount,
            boolean reconciled,
            String  failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record InventoryDiagnostic(
            String  orderId,
            String  reservationStatus,
            List<ReservationEntry> reservations,
            List<TransactionEntry> transactions
    ) {}

    public record ReservationEntry(
            Long    productId,
            String  productName,
            int     reservedQuantity,
            String  status
    ) {}

    public record TransactionEntry(
            String  transactionType,
            Long    productId,
            int     quantity,
            Instant createdAt
    ) {}

    public record LogEntry(
            String  serviceName,
            String  level,
            Instant timestamp,
            String  message,
            String  traceId
    ) {}

    public record TraceDiagnostic(
            String       traceId,
            long         totalDurationMs,
            List<SpanEntry> spans,
            String       slowestService,
            long         slowestSpanMs,
            boolean      hasError,
            String       errorService,
            String       errorMessage
    ) {}

    public record SpanEntry(
            String  service,
            String  operation,
            long    durationMs,
            boolean error,
            String  errorMessage
    ) {}

    public record RabbitMqDiagnostic(
            boolean        brokerReachable,
            List<QueueInfo> queues,
            List<DlqEntry>  dlqEntries
    ) {}

    public record QueueInfo(
            String  name,
            int     messageCount,
            int     consumerCount,
            String  state
    ) {}

    public record DlqEntry(
            String  queue,
            String  routingKey,
            String  correlationId,
            String  eventType,
            Instant deadLettered
    ) {}

    public record OutboxDiagnostic(
            String       serviceName,
            String       correlationId,
            List<OutboxEntry> events
    ) {}

    public record OutboxEntry(
            Long    id,
            String  eventType,
            String  status,
            int     retryCount,
            int     maxRetries,
            String  errorMessage,
            String  aggregateId,
            String  aggregateType,
            Instant createdAt,
            Instant publishedAt
    ) {}

    public record ServiceHealthSnapshot(
            List<ServiceStatus> services
    ) {}

    public record ServiceStatus(
            String  name,
            String  status,       // UP / DOWN / UNKNOWN
            String  details
    ) {}
}
