package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductService;
import tr.com.vedatayaz.ecommerce.product.product.VedatStockService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductRequest;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatStockUpdateRequest;

import org.springframework.data.domain.Pageable;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Products (Admin)", description = "Vedat: admin urun yonetimi")
public class VedatAdminProductController {

    private final VedatProductService productService;
    private final VedatStockService stockService;

    @GetMapping
    @Operation(summary = "Admin urun listeleme")
    public VedatApiResponse<VedatPagedResponse<VedatProductDetailResponse>> listele(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String q,
            Pageable pageable) {

        log.info("Vedat: Admin urun listesi isteniyor — sellerId={}, q={}", sellerId, q);
        try {
            // Admin her seyi gorur: aktifMi = null, inStock = null vb.
            VedatProductSpecifications.VedatProductFilter filtre = new VedatProductSpecifications.VedatProductFilter(
                    categoryId, null, brand, null, null, null, q, null, sellerId);
            VedatPagedResponse<VedatProductDetailResponse> result = productService.araAdmin(filtre, pageable);
            log.info("Vedat: Admin urun listesi basariyla donuldu — toplam={}", result.totalElements());
            return VedatApiResponse.ok(result);
        } catch (Exception e) {
            log.error("Vedat: Admin urun listeleme hatasi: {}", e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping
    @Operation(summary = "Yeni urun ekle")
    public ResponseEntity<VedatApiResponse<VedatProductDetailResponse>> olustur(
            @Valid @RequestBody VedatProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(productService.olustur(request), "Urun eklendi"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Urun guncelle")
    public VedatApiResponse<VedatProductDetailResponse> guncelle(
            @PathVariable Long id,
            @Valid @RequestBody VedatProductRequest request) {
        return VedatApiResponse.ok(productService.guncelle(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Urun soft delete")
    public VedatApiResponse<Void> sil(@PathVariable Long id) {
        productService.softDelete(id);
        return VedatApiResponse.ok(null, "Urun pasiflestirildi");
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Urun aktif/pasif durumunu degistir")
    public VedatApiResponse<Void> durumDegistir(@PathVariable Long id, @RequestParam boolean active) {
        productService.durumDegistir(id, active);
        return VedatApiResponse.ok(null, "Durum guncellendi");
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Manuel stok guncelle")
    public VedatApiResponse<Void> stokGuncelle(
            @PathVariable Long id,
            @Valid @RequestBody VedatStockUpdateRequest request) {
        stockService.manuelStokGuncelle(id, request.yeniStokMiktari(), request.aciklama());
        return VedatApiResponse.ok(null, "Stok guncellendi");
    }
}
