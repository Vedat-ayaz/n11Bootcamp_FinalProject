package tr.com.vedatayaz.ecommerce.order.returns;

import tr.com.vedatayaz.ecommerce.common.enums.ReturnStatus;

import java.time.Instant;

public record VedatReturnResponse(
        Long id,
        Long orderId,
        String orderNumber,
        Long productId,
        String productName,
        int quantity,
        ReturnStatus status,
        String reason,
        String description,
        String returnCargoCode,
        String returnInstructions,
        String rejectionReason,
        Instant createdAt,
        Instant approvedAt
) {}
