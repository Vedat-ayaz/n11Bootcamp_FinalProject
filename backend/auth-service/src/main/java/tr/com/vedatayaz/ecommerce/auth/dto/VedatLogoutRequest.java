package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatLogoutRequest(
        @NotBlank String refreshToken
) {}
