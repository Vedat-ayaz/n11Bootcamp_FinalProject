package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.math.BigDecimal;

public record PaymentCompletedPayload(
        Long paymentId,
        Long orderId,
        Long userId,
        String userEmail,
        BigDecimal paidAmount,
        String provider
) {
}
