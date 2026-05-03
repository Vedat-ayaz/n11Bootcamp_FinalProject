package tr.com.vedatayaz.ecommerce.copilot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.copilot.collector.VedatProductClient;
import tr.com.vedatayaz.ecommerce.copilot.collector.VedatProductClient.ProductResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatAiRecommendationService {

    private final VedatProductClient productClient;

    public List<ProductResponse> recommend(String query) {
        log.info("Vedat: AI Öneri isteği alındı - query: {}", query);
        
        try {
            String lowerQuery = query.toLowerCase();
            
            // Basit NLP mantığı: anahtar kelimeleri ayıkla
            String searchTerms = extractSearchTerms(lowerQuery);
            String color = extractColor(lowerQuery);
            String size = extractSize(lowerQuery);
            
            log.debug("Ayıklanan parametreler - searchTerms: {}, color: {}, size: {}", searchTerms, color, size);

            var apiResponse = productClient.search(searchTerms, null, null, null, 0, 50);
            var pagedData = apiResponse != null ? apiResponse.data() : null;
            List<ProductResponse> allMatches = pagedData != null && pagedData.content() != null
                    ? pagedData.content() : new ArrayList<>();

            // Renk ve beden filtrelerini uygula
            return allMatches.stream()
                    .filter(p -> color == null || (p.availableColors() != null && p.availableColors().stream().anyMatch(c -> c.toLowerCase().contains(color))))
                    .filter(p -> size == null || (p.availableSizes() != null && p.availableSizes().stream().anyMatch(s -> s.toLowerCase().equals(size))))
                    .limit(5)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Vedat: AI öneri hatası - query: {}, hata: {}", query, e.getMessage());
            return new ArrayList<>();
        }
    }

    private String extractSearchTerms(String query) {
        // Renk ve beden kelimelerini temizle, geri kalanları arama terimi yap
        String clean = query.replace("siyah", "").replace("beyaz", "").replace("mavi", "")
                            .replace("kırmızı", "").replace("xl", "").replace(" l ", "")
                            .replace(" m ", "").replace(" s ", "").replace("bana", "")
                            .replace("bul", "").replace("öner", "").trim();
        return clean.isEmpty() ? null : clean;
    }

    private String extractColor(String query) {
        if (query.contains("siyah")) return "siyah";
        if (query.contains("beyaz")) return "beyaz";
        if (query.contains("mavi")) return "mavi";
        if (query.contains("kırmızı")) return "kırmızı";
        return null;
    }

    private String extractSize(String query) {
        if (query.contains(" xl")) return "xl";
        if (query.contains(" l")) return "l";
        if (query.contains(" m")) return "m";
        if (query.contains(" s")) return "s";
        return null;
    }
}
