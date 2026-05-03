package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductReviewDto;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications.VedatProductFilter;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products (Public)", description = "Vedat: urun listeleme, arama, filtreleme, detay")
public class VedatProductController {

    private final VedatProductService productService;

    @GetMapping
    @Operation(summary = "Urun listeleme + filter + pagination")
    public VedatApiResponse<VedatPagedResponse<VedatProductResponse>> listele(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long sellerId,
            Pageable pageable) {

        VedatProductFilter filtre = new VedatProductFilter(
                categoryId, category, brand, minPrice, maxPrice, inStock, q, true, sellerId);
        return VedatApiResponse.ok(productService.ara(filtre, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Urun detay (id)")
    public VedatApiResponse<VedatProductDetailResponse> detay(@PathVariable Long id) {
        return VedatApiResponse.ok(productService.detayGetir(id));
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Urun yorumlarini getir")
    public VedatApiResponse<List<VedatProductReviewDto>> yorumlariGetir(@PathVariable Long id) {
        return VedatApiResponse.ok(productService.urunYorumlariniGetir(id));
    }

    @GetMapping("/{id}/similar")
    @Operation(summary = "Benzer urunleri getir (Recommendation)")
    public VedatApiResponse<List<VedatProductResponse>> benzerUrunler(
            @PathVariable Long id,
            @RequestParam(defaultValue = "6") int limit) {
        return VedatApiResponse.ok(productService.benzerUrunler(id, limit));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Urun detay (slug)")
    public VedatApiResponse<VedatProductDetailResponse> detaySlug(@PathVariable String slug) {
        return VedatApiResponse.ok(productService.detayGetirSlug(slug));
    }
}
