package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VedatForgotPasswordRequest(
        @NotBlank @Email String email
) {}
