package tr.com.vedatayaz.ecommerce.gateway.featureflag;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.VedatFeatureFlag;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Vedat: Gateway Global Filter — Maintenance Mode.
 *
 * MAINTENANCE_MODE flag'ı aktifse → tüm isteklere 503 döner.
 * Admin endpoint'leri (/api/admin/**) ve actuator endpoint'leri muaf tutulur.
 *
 * Öncelik (Order): -2 → Routing'den önce çalışır.
 */
@Component
@RequiredArgsConstructor
public class VedatMaintenanceFilter implements GlobalFilter, Ordered {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VedatMaintenanceFilter.class);

    /** Bu path'ler maintenance'dan muaftır. */
    private static final List<String> EXEMPT_PATHS = List.of(
            "/actuator",
            "/api/admin/feature-flags"
    );

    private final VedatFeatureFlagService featureFlagService;
    private final ObjectMapper objectMapper;

    @Override
    public int getOrder() {
        return -2; // Routing (Ordered.HIGHEST_PRECEDENCE = -2147483648) sonrası ama erkenden
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Muaf path'ler
        boolean exempt = EXEMPT_PATHS.stream().anyMatch(path::startsWith);
        if (exempt) {
            return chain.filter(exchange);
        }

        return featureFlagService.isEnabled(VedatFeatureFlag.MAINTENANCE_MODE)
                .flatMap(maintenanceAktif -> {
                    if (Boolean.TRUE.equals(maintenanceAktif)) {
                        log.warn("Vedat: MAINTENANCE_MODE aktif — istek reddedildi: {}", path);
                        return bakimYaniti(exchange);
                    }
                    return chain.filter(exchange);
                });
    }

    private Mono<Void> bakimYaniti(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        response.getHeaders().set(HttpHeaders.CONTENT_TYPE,
                MediaType.APPLICATION_JSON_VALUE);
        response.getHeaders().set("Retry-After", "3600");

        VedatApiResponse<?> body = VedatApiResponse.hata(
                VedatErrorCode.MAINTENANCE_MODE,
                "Sistem şu anda bakımdadır. Lütfen daha sonra tekrar deneyiniz.");
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(body);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Bakım modu aktif\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        }
    }
}
