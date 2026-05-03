package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VedatResetPasswordRequest(
        @NotBlank String token,

        @NotBlank
        @Size(min = 8, max = 64)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Sifre harf ve rakam icermeli")
        String newPassword
) {}
