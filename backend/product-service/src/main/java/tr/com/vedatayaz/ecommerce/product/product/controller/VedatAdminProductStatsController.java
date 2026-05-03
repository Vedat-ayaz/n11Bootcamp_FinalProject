package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/products/stats")
@RequiredArgsConstructor
@Tag(name = "Admin Product Stats", description = "Admin Dashboard için ürün istatistikleri")
public class VedatAdminProductStatsController {

    private final VedatProductRepository productRepository;

    @GetMapping
    @Operation(summary = "Platform ürün istatistiklerini getir")
    public VedatApiResponse<Map<String, Long>> getStats() {
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.countByActiveTrueAndDeletedFalse();
        
        return VedatApiResponse.ok(Map.of(
                "totalProducts", totalProducts,
                "activeProducts", activeProducts
        ));
    }
}
