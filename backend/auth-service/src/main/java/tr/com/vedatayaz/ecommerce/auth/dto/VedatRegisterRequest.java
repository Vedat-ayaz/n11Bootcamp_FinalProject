package tr.com.vedatayaz.ecommerce.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VedatRegisterRequest(

        @NotBlank(message = "Email zorunludur")
        @Email(message = "Gecerli bir email girin")
        String email,

        @NotBlank(message = "Sifre zorunludur")
        @Size(min = 8, max = 64, message = "Sifre en az 8 karakter olmali")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Sifre harf ve rakam icermeli")
        String password,

        @NotBlank(message = "Ad zorunludur")
        @Size(max = 80)
        String firstName,

        @NotBlank(message = "Soyad zorunludur")
        @Size(max = 80)
        String lastName,

        @Pattern(regexp = "^$|^\\+?[0-9]{10,15}$", message = "Telefon formati gecersiz")
        String phone
) {}
