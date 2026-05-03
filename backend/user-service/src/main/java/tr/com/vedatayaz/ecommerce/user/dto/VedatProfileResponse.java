package tr.com.vedatayaz.ecommerce.user.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record VedatProfileResponse(
        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        String avatarUrl,
        LocalDate birthDate,
        String gender,
        List<VedatAddressResponse> adresler,
        Instant createdAt
) {}
