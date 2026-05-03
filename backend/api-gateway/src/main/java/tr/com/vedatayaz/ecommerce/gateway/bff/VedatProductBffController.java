package tr.com.vedatayaz.ecommerce.gateway.bff;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.util.List;
import java.util.Map;

/**
 * Vedat: Backend For Frontend (BFF) Aggregate Controller.
 * Tek bir istekte birden fazla servisten/endpoint'ten veri toplayarak
 * frontend yükünü ve latency'yi azaltır.
 */
@Slf4j
@RestController
@RequestMapping("/api/bff/products")
@RequiredArgsConstructor
public class VedatProductBffController {

    private final WebClient.Builder webClientBuilder;

    @GetMapping("/{id}/details-all")
    public Mono<VedatApiResponse<Map<String, Object>>> getProductDetailsAggregate(@PathVariable Long id) {
        log.debug("Vedat: BFF aggregate istegi - productId={}", id);

        // 1. Detay bilgisi
        Mono<Object> detailMono = webClientBuilder.build().get()
                .uri("http://product-service/api/products/{id}", id)
                .retrieve()
                .bodyToMono(Object.class)
                .onErrorResume(e -> Mono.just(Map.of("error", "Detay getirilemedi")));

        // 2. Yorumlar
        Mono<Object> reviewsMono = webClientBuilder.build().get()
                .uri("http://product-service/api/products/{id}/reviews", id)
                .retrieve()
                .bodyToMono(Object.class)
                .onErrorResume(e -> Mono.just(List.of()));

        // 3. Benzer Urunler
        Mono<Object> similarMono = webClientBuilder.build().get()
                .uri("http://product-service/api/products/{id}/similar", id)
                .retrieve()
                .bodyToMono(Object.class)
                .onErrorResume(e -> Mono.just(List.of()));

        // Hepsini birlestir
        return Mono.zip(detailMono, reviewsMono, similarMono)
                .map(tuple -> {
                    Map<String, Object> result = Map.of(
                            "product", tuple.getT1(),
                            "reviews", tuple.getT2(),
                            "similar", tuple.getT3()
                    );
                    return VedatApiResponse.ok(result);
                });
    }
}
