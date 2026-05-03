package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductRequest;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductResponse;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications;

import tr.com.vedatayaz.ecommerce.product.product.VedatProductImageService;

@RestController
@RequestMapping("/api/seller/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER')")
@Tag(name = "Products (Seller)", description = "Vedat: satici urun yonetimi")
public class VedatSellerProductController {

    private final VedatProductService productService;
    private final VedatProductImageService productImageService;

    @GetMapping
    @Operation(summary = "Saticinin kendi urunlerini listelemesi")
    public VedatApiResponse<VedatPagedResponse<VedatProductDetailResponse>> listele(
            @RequestHeader("X-Vedat-User-Id") Long sellerId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String q,
            Pageable pageable) {

        // Sadece bu saticiya ait urunler listelenecek
        VedatProductSpecifications.VedatProductFilter filtre = new VedatProductSpecifications.VedatProductFilter(
                categoryId, null, brand, null, null, null, q, null, sellerId);
        return VedatApiResponse.ok(productService.araAdmin(filtre, pageable));
    }

    @PostMapping
    @Operation(summary = "Satici tarafindan yeni urun ekleme")
    public ResponseEntity<VedatApiResponse<VedatProductDetailResponse>> olustur(
            @RequestHeader("X-Vedat-User-Id") Long sellerId,
            @Valid @RequestBody VedatProductRequest request) {
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(productService.olusturSatici(sellerId, request), "Urun eklendi"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Satici tarafindan urun guncelleme")
    public VedatApiResponse<VedatProductDetailResponse> guncelle(
            @PathVariable Long id,
            @RequestHeader("X-Vedat-User-Id") Long sellerId,
            @Valid @RequestBody VedatProductRequest request) {
            
        return VedatApiResponse.ok(productService.guncelleSatici(id, sellerId, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Satici tarafindan urun silme (soft delete)")
    public VedatApiResponse<Void> sil(
            @PathVariable Long id,
            @RequestHeader("X-Vedat-User-Id") Long sellerId) {
            
        productService.softDeleteSatici(id, sellerId);
        return VedatApiResponse.ok(null, "Urun silindi");
    }

    @PostMapping("/{id}/images")
    @Operation(summary = "Satici tarafindan urune gorsel ekleme")
    public VedatApiResponse<VedatProductDetailResponse> uploadImages(
            @PathVariable Long id,
            @RequestHeader("X-Vedat-User-Id") Long sellerId,
            @RequestParam("files") java.util.List<org.springframework.web.multipart.MultipartFile> files) {
            
        // Guvenlik kontrolu: urun bu saticiya mi ait?
        VedatProductDetailResponse product = productService.detayGetir(id);
        if (!sellerId.equals(product.sellerId())) {
            throw new tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException(
                tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode.UNAUTHORIZED_OPERATION, 
                "Sadece kendi urunlerinize gorsel ekleyebilirsiniz"
            );
        }
        
        return VedatApiResponse.ok(productImageService.uploadImages(id, files));
    }
}
