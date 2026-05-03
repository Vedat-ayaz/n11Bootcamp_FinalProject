package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatRefreshTokenRequest(
        @NotBlank String refreshToken
) {}
