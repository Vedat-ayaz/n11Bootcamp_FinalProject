package tr.com.vedatayaz.ecommerce.auth.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Vedat: /api/auth/login icin IP bazli rate limit. Bucket4j ile in-memory bucket.
 * Production'da Redis-backed Bucket4j onerilir; bootcamp icin in-memory yeterli.
 */
@Slf4j
@Component
public class VedatLoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/api/auth/login";

    private final int kapasite;
    private final long pencereSaniye;
    private final ConcurrentMap<String, Bucket> ipBucketMap = new ConcurrentHashMap<>();

    public VedatLoginRateLimitFilter(@Value("${vedat.security.rate-limit.login-capacity:5}") int kapasite,
                                     @Value("${vedat.security.rate-limit.login-refill-period-seconds:60}") long pencereSaniye) {
        this.kapasite = kapasite;
        this.pencereSaniye = pencereSaniye;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {

        if (!LOGIN_PATH.equals(request.getRequestURI()) || !"POST".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String ip = istemciIpsiniBul(request);
        Bucket bucket = ipBucketMap.computeIfAbsent(ip, this::yeniBucketOlustur);

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            log.warn("Vedat: rate limit asildi - ip={}", ip);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(pencereSaniye));
            response.setContentType("application/json");
            response.getWriter().write("{\"errorCode\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Cok fazla deneme. Lutfen biraz sonra tekrar deneyin.\"}");
        }
    }

    private Bucket yeniBucketOlustur(String key) {
        Bandwidth limit = Bandwidth.classic(kapasite, Refill.greedy(kapasite, Duration.ofSeconds(pencereSaniye)));
        return Bucket.builder().addLimit(limit).build();
    }

    private String istemciIpsiniBul(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
