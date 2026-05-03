package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VedatLoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {}
