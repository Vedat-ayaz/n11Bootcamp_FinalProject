package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductImageService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products/{productId}/images")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Product Images (Admin)", description = "Vedat: urun gorsel yukleme ve yonetimi")
public class VedatAdminProductImageController {

    private final VedatProductImageService productImageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Urun gorseli yukle")
    public VedatApiResponse<VedatProductDetailResponse> uploadImages(
            @PathVariable Long productId,
            @RequestPart("files") List<MultipartFile> files) {
        return VedatApiResponse.ok(productImageService.uploadImages(productId, files), "Gorsel yuklendi");
    }

    @DeleteMapping("/{imageId}")
    @Operation(summary = "Urun gorselini sil")
    public VedatApiResponse<VedatProductDetailResponse> deleteImage(
            @PathVariable Long productId,
            @PathVariable Long imageId) {
        return VedatApiResponse.ok(productImageService.deleteImage(productId, imageId), "Gorsel silindi");
    }

    @PatchMapping("/{imageId}/main")
    @Operation(summary = "Ana urun gorselini sec")
    public VedatApiResponse<VedatProductDetailResponse> makeMainImage(
            @PathVariable Long productId,
            @PathVariable Long imageId) {
        return VedatApiResponse.ok(productImageService.makeMainImage(productId, imageId), "Ana gorsel guncellendi");
    }
}
