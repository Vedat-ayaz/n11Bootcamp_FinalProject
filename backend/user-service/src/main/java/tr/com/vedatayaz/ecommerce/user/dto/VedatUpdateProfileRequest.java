package tr.com.vedatayaz.ecommerce.user.dto;

import java.time.LocalDate;

public record VedatUpdateProfileRequest(
        String firstName,
        String lastName,
        String phone,
        String avatarUrl,
        LocalDate birthDate,
        String gender
) {}
