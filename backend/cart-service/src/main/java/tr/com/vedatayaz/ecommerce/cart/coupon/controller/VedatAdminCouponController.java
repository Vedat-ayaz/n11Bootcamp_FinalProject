package tr.com.vedatayaz.ecommerce.cart.coupon.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCouponService;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponRequest;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/admin/coupons")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Coupons (Admin)")
public class VedatAdminCouponController {

    private final VedatCouponService couponService;

    @GetMapping
    @Operation(summary = "Tum kuponlari listele")
    public VedatApiResponse<List<VedatCouponResponse>> tumKuponlar() {
        return VedatApiResponse.ok(couponService.tumKuponlar());
    }

    @PostMapping
    @Operation(summary = "Yeni kupon olustur")
    public ResponseEntity<VedatApiResponse<VedatCouponResponse>> olustur(@Valid @RequestBody VedatCouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(couponService.olustur(request), "Kupon olusturuldu"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Kupon guncelle")
    public VedatApiResponse<VedatCouponResponse> guncelle(@PathVariable Long id, @Valid @RequestBody VedatCouponRequest request) {
        return VedatApiResponse.ok(couponService.guncelle(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Kupon pasiflestir")
    public VedatApiResponse<Void> sil(@PathVariable Long id) {
        couponService.sil(id);
        return VedatApiResponse.ok(null, "Kupon pasiflestirildi");
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Kupon aktiflik durumunu degistir")
    public VedatApiResponse<VedatCouponResponse> toggle(@PathVariable Long id) {
        return VedatApiResponse.ok(couponService.toggleAktiflik(id));
    }
}
