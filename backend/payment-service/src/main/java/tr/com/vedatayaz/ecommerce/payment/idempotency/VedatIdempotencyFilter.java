package tr.com.vedatayaz.ecommerce.payment.idempotency;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.IdempotencyStatus;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Vedat: Idempotency Filter — payment endpoint'lerinde duplicate isteği önler.
 *
 * Header: X-Idempotency-Key: <uuid>
 *
 * Akış:
 *  1. X-Idempotency-Key yoksa → filtre atlanır.
 *  2. Key daha önce görülmemişse → PROCESSING kaydı oluştur, isteği işle.
 *  3. Key COMPLETED ise → cache'li response'u döndür (200).
 *  4. Key PROCESSING ise → 409 Conflict (başka thread işliyor).
 *  5. Key FAILED ise → 200 dön, retry izin ver (yeni PROCESSING başlatılır).
 *  6. İşlem bitince response_body kaydet → COMPLETED.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatIdempotencyFilter extends OncePerRequestFilter {

    private static final String HEADER_IDEMPOTENCY_KEY = "X-Idempotency-Key";

    /** Idempotency sadece bu path'lerde uygulanır. */
    private static final List<String> IDEMPOTENCY_PATHS = List.of(
            "/api/payment/initiate",
            "/api/payment/*/callback"
    );

    private final VedatIdempotencyKeyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Sadece POST ve idempotency path'lerde uygula
        if (!"POST".equals(request.getMethod())) return true;
        return IDEMPOTENCY_PATHS.stream().noneMatch(p -> pathMatcher.match(p, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String idempotencyKeyValue = request.getHeader(HEADER_IDEMPOTENCY_KEY);

        // Header yoksa → doğrudan geç
        if (idempotencyKeyValue == null || idempotencyKeyValue.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<VedatIdempotencyKey> mevcutKey =
                idempotencyRepository.findByIdempotencyKey(idempotencyKeyValue);

        if (mevcutKey.isPresent()) {
            VedatIdempotencyKey key = mevcutKey.get();

            if (key.suresiGectiMi()) {
                // Süresi dolmuş key → yeni istek gibi davran
                idempotencyRepository.delete(key);
                isleVeCacheKaydet(request, response, filterChain, idempotencyKeyValue);
                return;
            }

            if (key.tamamlandiMi()) {
                // Cache HIT: kaydedilmiş response'u döndür
                log.debug("Vedat: Idempotency cache hit - key={}", idempotencyKeyValue);
                response.setStatus(key.getResponseStatus() != null
                        ? key.getResponseStatus() : HttpStatus.OK.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(key.getResponseBody());
                return;
            }

            if (key.islemDevamEdiyorMu()) {
                // Başka bir thread işliyor → 409
                log.warn("Vedat: Idempotency conflict (PROCESSING) - key={}", idempotencyKeyValue);
                response.setStatus(HttpStatus.CONFLICT.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                var errorResp = VedatApiResponse.hata(VedatErrorCode.IDEMPOTENCY_KEY_CONFLICT,
                        "Bu istek hâlâ işleniyor, lütfen bekleyin");
                response.getWriter().write(objectMapper.writeValueAsString(errorResp));
                return;
            }

            // FAILED → yeniden dene izni ver, kaydı sil
            idempotencyRepository.delete(key);
        }

        isleVeCacheKaydet(request, response, filterChain, idempotencyKeyValue);
    }

    private void isleVeCacheKaydet(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain,
                                    String keyValue) throws IOException, ServletException {
        // Önce PROCESSING kaydı oluştur (başka thread 409 alır)
        Long userId = extractUserId(request);
        VedatIdempotencyKey idempotencyKey = VedatIdempotencyKey.builder()
                .idempotencyKey(keyValue)
                .requestPath(request.getRequestURI())
                .requestMethod(request.getMethod())
                .userId(userId)
                .status(IdempotencyStatus.PROCESSING)
                .build();

        try {
            idempotencyRepository.save(idempotencyKey);
        } catch (Exception ex) {
            // Race condition — başka thread zaten kaydetmiş → 409
            response.setStatus(HttpStatus.CONFLICT.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            var errorResp = VedatApiResponse.hata(VedatErrorCode.IDEMPOTENCY_KEY_CONFLICT,
                    "Eşzamanlı istek tespit edildi");
            response.getWriter().write(objectMapper.writeValueAsString(errorResp));
            return;
        }

        // Response'u yakala
        ContentCachingResponseWrapper wrappedResponse =
                new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(request, wrappedResponse);

            // Response body'yi cache'le
            String responseBody = new String(
                    wrappedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);

            idempotencyKey.setStatus(IdempotencyStatus.COMPLETED);
            idempotencyKey.setResponseStatus(wrappedResponse.getStatus());
            idempotencyKey.setResponseBody(responseBody);
            idempotencyRepository.save(idempotencyKey);

            wrappedResponse.copyBodyToResponse();

        } catch (Exception ex) {
            idempotencyKey.setStatus(IdempotencyStatus.FAILED);
            idempotencyKey.setErrorMessage(ex.getMessage());
            idempotencyRepository.save(idempotencyKey);
            throw ex;
        }
    }

    private Long extractUserId(HttpServletRequest request) {
        try {
            String userIdHeader = request.getHeader("X-Vedat-User-Id");
            return userIdHeader != null ? Long.parseLong(userIdHeader) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
