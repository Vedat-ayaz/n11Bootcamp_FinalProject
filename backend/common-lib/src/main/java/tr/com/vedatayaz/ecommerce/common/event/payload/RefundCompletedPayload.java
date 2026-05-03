package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Iyzico iade islemi tamamlandiginda yayinlanan event payload'i.
 * notification-service bu event'i alarak kullaniciya bildirim gonderir.
 */
public record RefundCompletedPayload(

        Long refundId,
        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        BigDecimal refundedAmount,
        String currency,
        String iyzicoRefundId,
        Instant completedAt

) {}
