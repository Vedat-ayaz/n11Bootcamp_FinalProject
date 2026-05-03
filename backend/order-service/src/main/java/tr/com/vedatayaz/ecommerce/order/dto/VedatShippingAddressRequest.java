package tr.com.vedatayaz.ecommerce.order.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatShippingAddressRequest(
        @NotBlank String fullName,
        @NotBlank String phone,
        @NotBlank String addressLine,
        @NotBlank String city,
        String district,
        String zipCode
) {}
