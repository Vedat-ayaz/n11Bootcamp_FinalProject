package tr.com.vedatayaz.ecommerce.copilot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.copilot.service.VedatAiRecommendationService;
import tr.com.vedatayaz.ecommerce.copilot.collector.VedatProductClient.ProductResponse;

import java.util.List;

/**
 * Vedat: AI Ürün Öneri Danışmanı — tüm kullanıcılar erişebilir.
 */
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class VedatAiRecommendationController {

    private final VedatAiRecommendationService recommendationService;

    @GetMapping("/recommend")
    public ResponseEntity<List<ProductResponse>> recommend(@RequestParam String q) {
        return ResponseEntity.ok(recommendationService.recommend(q));
    }
}
