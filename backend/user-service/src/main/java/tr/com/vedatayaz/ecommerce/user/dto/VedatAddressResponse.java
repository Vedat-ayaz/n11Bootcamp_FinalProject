package tr.com.vedatayaz.ecommerce.user.dto;

public record VedatAddressResponse(
        Long id,
        String title,
        String fullName,
        String phone,
        String addressLine,
        String city,
        String district,
        String zipCode,
        String country,
        boolean isDefault
) {}
