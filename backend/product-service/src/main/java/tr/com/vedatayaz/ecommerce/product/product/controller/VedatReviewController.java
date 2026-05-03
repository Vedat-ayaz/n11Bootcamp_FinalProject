package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductReviewDto;
import tr.com.vedatayaz.ecommerce.product.security.VedatGatewayUser;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Vedat: urun yorumlari (yazma/silme)")
public class VedatReviewController {

    private final VedatProductService productService;

    @PostMapping("/product/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Urun yorumu ekle")
    public VedatApiResponse<Void> ekle(
            @PathVariable Long productId,
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatProductReviewDto request) {
        
        productService.yorumEkle(productId, user.userId(), user.email(), request);
        return VedatApiResponse.ok(null, "Yorum eklendi");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Yorum sil (BOLA)")
    @PreAuthorize("@reviewPermissionService.canManageReview(#id, authentication)")
    public VedatApiResponse<Void> sil(@PathVariable Long id) {
        productService.yorumSil(id);
        return VedatApiResponse.ok(null, "Yorum silindi");
    }
}
