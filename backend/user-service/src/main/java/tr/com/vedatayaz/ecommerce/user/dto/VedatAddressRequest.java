package tr.com.vedatayaz.ecommerce.user.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatAddressRequest(
        @NotBlank String title,
        @NotBlank String fullName,
        @NotBlank String phone,
        @NotBlank String addressLine,
        @NotBlank String city,
        String district,
        String zipCode,
        boolean isDefault
) {}
