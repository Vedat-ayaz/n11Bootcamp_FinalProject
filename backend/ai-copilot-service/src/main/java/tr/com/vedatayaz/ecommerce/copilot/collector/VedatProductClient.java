package tr.com.vedatayaz.ecommerce.copilot.collector;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;

import java.math.BigDecimal;

/**
 * Vedat: Product-service ile iletişim kuran Feign client.
 */
@FeignClient(name = "vedat-product-service")
public interface VedatProductClient {

    @GetMapping("/api/products")
    VedatApiResponse<VedatPagedResponse<ProductResponse>> search(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    );

    record ProductResponse(
            Long id,
            String name,
            String slug,
            BigDecimal price,
            String brand,
            String mainImageUrl,
            String categorySlug,
            java.util.List<String> availableColors,
            java.util.List<String> availableSizes
    ) {}
}
