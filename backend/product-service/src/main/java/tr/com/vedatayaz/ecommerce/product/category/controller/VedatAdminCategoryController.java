package tr.com.vedatayaz.ecommerce.product.category.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.category.VedatCategoryService;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryRequest;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryResponse;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Categories (Admin)")
public class VedatAdminCategoryController {

    private final VedatCategoryService categoryService;

    @PostMapping
    @Operation(summary = "Yeni kategori")
    public ResponseEntity<VedatApiResponse<VedatCategoryResponse>> olustur(
            @Valid @RequestBody VedatCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(categoryService.olustur(request), "Kategori eklendi"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Kategori guncelle")
    public VedatApiResponse<VedatCategoryResponse> guncelle(
            @PathVariable Long id,
            @Valid @RequestBody VedatCategoryRequest request) {
        return VedatApiResponse.ok(categoryService.guncelle(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Kategori sil (pasiflestir)")
    public VedatApiResponse<Void> sil(@PathVariable Long id) {
        categoryService.sil(id);
        return VedatApiResponse.ok(null, "Kategori pasiflestirildi");
    }
}
