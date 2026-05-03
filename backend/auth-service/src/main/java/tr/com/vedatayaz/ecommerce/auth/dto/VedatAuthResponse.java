package tr.com.vedatayaz.ecommerce.auth.dto;

import java.time.Instant;
import java.util.List;

public record VedatAuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Instant accessTokenExpiresAt,
        Long userId,
        String email,
        String firstName,
        String lastName,
        List<String> roles
) {}
