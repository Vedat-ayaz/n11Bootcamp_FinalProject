package tr.com.vedatayaz.ecommerce.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tr.com.vedatayaz.ecommerce.common.security.VedatSecurityHeaders;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * Vedat: gateway level JWT validation. Public endpointler whitelist'tedir.
 * Diger tum istekler icin JWT zorunludur. Validation basarili olursa
 * userId, email, roles header'lari downstream'e iletilir.
 */
@Component
public class VedatJwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VedatJwtAuthenticationFilter.class);

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/refresh-token",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/products",
            "/api/categories",
            "/api/ai-assistant",
            "/api/sellers",
            "/api/payment/3ds",
            "/api/payment/callback",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );

    private final SecretKey vedatJwtKey;

    public VedatJwtAuthenticationFilter(@Value("${vedat.security.jwt.secret}") String secret) {
        this.vedatJwtKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        ServerHttpRequest mutatedRequest = ensureCorrelationId(request);

        if (isPublic(path)) {
            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        }

        String authHeader = mutatedRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, "Authorization header eksik");
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(vedatJwtKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = String.valueOf(claims.get("userId"));
            String email  = String.valueOf(claims.get("email"));
            Object rolesClaim = claims.get("roles");
            String roles = rolesClaim == null ? "" : rolesClaim.toString();

            ServerHttpRequest withIdentity = mutatedRequest.mutate()
                    .header(VedatSecurityHeaders.HEADER_USER_ID, userId)
                    .header(VedatSecurityHeaders.HEADER_USER_EMAIL, email)
                    .header(VedatSecurityHeaders.HEADER_USER_ROLES, roles)
                    .build();

            return chain.filter(exchange.mutate().request(withIdentity).build());

        } catch (JwtException ex) {
            log.warn("Vedat gateway JWT dogrulama hatasi: {}", ex.getMessage());
            return reject(exchange, "Gecersiz veya suresi dolmus token");
        }
    }

    private boolean isPublic(String path) {
        // /api/sellers/me ve /api/sellers/me/ her zaman auth gerektirir
        if (path.startsWith("/api/sellers/me")) {
            return false;
        }
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private ServerHttpRequest ensureCorrelationId(ServerHttpRequest request) {
        if (request.getHeaders().containsKey(VedatSecurityHeaders.CORRELATION_ID)) {
            return request;
        }
        String generated = UUID.randomUUID().toString();
        return request.mutate().header(VedatSecurityHeaders.CORRELATION_ID, generated).build();
    }

    private Mono<Void> reject(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("X-Vedat-Auth-Error", message);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100; // mumkun oldugunca erken cal
    }
}
