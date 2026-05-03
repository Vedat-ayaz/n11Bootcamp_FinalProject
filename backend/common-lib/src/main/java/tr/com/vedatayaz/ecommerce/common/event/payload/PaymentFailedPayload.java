package tr.com.vedatayaz.ecommerce.common.event.payload;

public record PaymentFailedPayload(
        Long orderId,
        Long userId,
        String userEmail,
        String reason
) {
}
