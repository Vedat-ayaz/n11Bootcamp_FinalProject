package tr.com.vedatayaz.ecommerce.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRoleName;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Vedat: tum JWT (access + refresh) uretim ve dogrulama mantigi tek noktada.
 * SRP: bu sinif sadece JWT ile ilgili. Refresh token DB persist islemi
 * VedatRefreshTokenService'in sorumlulugundadir.
 */
@Slf4j
@Component
public class VedatJwtTokenProvider {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_EMAIL   = "email";
    private static final String CLAIM_ROLES   = "roles";
    private static final String CLAIM_TYPE    = "type";

    public static final String TYPE_ACCESS  = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final VedatJwtProperties props;
    private final SecretKey vedatKey;

    public VedatJwtTokenProvider(VedatJwtProperties props) {
        this.props = props;
        this.vedatKey = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String erisimTokeniUret(VedatUser kullanici) {
        return tokenUret(kullanici, props.getAccessExpirationMs(), TYPE_ACCESS);
    }

    public String yenilemeTokeniUret(VedatUser kullanici) {
        return tokenUret(kullanici, props.getRefreshExpirationMs(), TYPE_REFRESH);
    }

    public Instant accessTokenSonGecerlilik() {
        return Instant.now().plusMillis(props.getAccessExpirationMs());
    }

    public Instant refreshTokenSonGecerlilik() {
        return Instant.now().plusMillis(props.getRefreshExpirationMs());
    }

    public Claims tokenIcerigiCoz(String token) {
        return Jwts.parser()
                .verifyWith(vedatKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean tokenGecerliMi(String token) {
        try {
            tokenIcerigiCoz(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Vedat: gecersiz JWT - {}", ex.getMessage());
            return false;
        }
    }

    private String tokenUret(VedatUser kullanici, long expirationMs, String type) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(expirationMs);

        List<String> roller = kullanici.getRoles().stream()
                .map(r -> r.getName().name())
                .toList();

        return Jwts.builder()
                .issuer(props.getIssuer())
                .subject(kullanici.getEmail())
                .claim(CLAIM_USER_ID, kullanici.getId())
                .claim(CLAIM_EMAIL, kullanici.getEmail())
                .claim(CLAIM_ROLES, String.join(",", roller))
                .claim(CLAIM_TYPE, type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(vedatKey, Jwts.SIG.HS256)
                .compact();
    }

    public Long claimUserId(Claims claims) {
        Object v = claims.get(CLAIM_USER_ID);
        return v == null ? null : Long.valueOf(v.toString());
    }

    public String claimEmail(Claims claims) {
        return String.valueOf(claims.get(CLAIM_EMAIL));
    }

    public List<VedatRoleName> claimRoles(Claims claims) {
        Object roles = claims.get(CLAIM_ROLES);
        if (roles == null) return List.of();
        String[] split = roles.toString().split(",");
        return java.util.Arrays.stream(split)
                .filter(s -> !s.isBlank())
                .map(VedatRoleName::valueOf)
                .toList();
    }

    public String claimType(Claims claims) {
        return String.valueOf(claims.get(CLAIM_TYPE));
    }
}
