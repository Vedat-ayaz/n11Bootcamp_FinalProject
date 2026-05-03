package tr.com.vedatayaz.ecommerce.common.event.payload;

public record UserRegisteredPayload(
        Long userId,
        String email,
        String firstName,
        String lastName
) {
}
