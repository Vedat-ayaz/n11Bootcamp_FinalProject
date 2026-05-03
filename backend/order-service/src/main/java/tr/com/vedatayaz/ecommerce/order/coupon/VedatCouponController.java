package tr.com.vedatayaz.ecommerce.order.coupon;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.math.BigDecimal;

/**
 * Vedat: Kupon endpoint'leri.
 *
 * POST /api/coupons/validate      → kupon geçerliliği + indirim tutarı
 * POST /api/admin/coupons         → yeni kupon oluştur (admin)
 * DELETE /api/admin/coupons/{id}  → kuponu devre dışı bırak (admin)
 */
@RestController
@RequiredArgsConstructor
public class VedatCouponController {

    private final VedatCouponService couponService;

    /**
     * Kullanıcı tarafı: kuponu doğrula ve indirim tutarını öğren.
     * Ödeme öncesi çağrılır.
     */
    @PostMapping("/api/coupons/validate")
    public ResponseEntity<VedatApiResponse<CouponValidateResponse>> validateCoupon(
            @RequestBody CouponValidateRequest request,
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        BigDecimal discount = couponService.kuponuDogrula(
                request.couponCode(), userId, request.orderAmount());

        return ResponseEntity.ok(VedatApiResponse.ok(
                new CouponValidateResponse(request.couponCode(), discount,
                        request.orderAmount().subtract(discount))));
    }

    /**
     * Admin: yeni kupon oluştur.
     */
    @PostMapping("/api/admin/coupons")
    public ResponseEntity<VedatApiResponse<VedatCoupon>> createCoupon(
            @RequestBody VedatCoupon coupon) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(couponService.kuponOlustur(coupon)));
    }

    /**
     * Admin: kuponu devre dışı bırak.
     */
    @DeleteMapping("/api/admin/coupons/{couponId}")
    public ResponseEntity<VedatApiResponse<String>> deactivateCoupon(
            @PathVariable Long couponId) {
        couponService.kuponuDevreDisiiBirak(couponId);
        return ResponseEntity.ok(VedatApiResponse.ok("Kupon devre dışı bırakıldı"));
    }

    // ── Request / Response records ─────────────────────────────────

    public record CouponValidateRequest(String couponCode, BigDecimal orderAmount) {}

    public record CouponValidateResponse(String couponCode, BigDecimal discount, BigDecimal finalAmount) {}
}
