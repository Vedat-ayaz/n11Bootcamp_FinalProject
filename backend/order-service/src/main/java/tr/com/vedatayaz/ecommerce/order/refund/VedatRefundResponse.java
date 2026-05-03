package tr.com.vedatayaz.ecommerce.order.refund;

import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record VedatRefundResponse(
        Long id,
        Long orderId,
        String orderNumber,
        BigDecimal refundAmount,
        String currency,
        RefundStatus status,
        String reason,
        String description,
        String rejectionReason,
        Instant createdAt,
        Instant processedAt
) {}
