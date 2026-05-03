package tr.com.vedatayaz.ecommerce.order.refund;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUserContextFilter;

import java.util.List;
import java.util.Map;

/**
 * Vedat: İade (Refund) REST API.
 *
 * Kullanıcı:
 *   POST   /api/refunds              → İade talep et
 *   GET    /api/refunds/mine         → Kendi iadelerini listele
 *
 * Admin:
 *   GET    /api/admin/refunds        → Tüm iadeleri listele (status filtresi)
 *   POST   /api/admin/refunds/{id}/approve → Onayla
 *   POST   /api/admin/refunds/{id}/reject  → Reddet
 */
@RestController
@RequiredArgsConstructor
public class VedatRefundController {

    private final VedatRefundService refundService;

    // ── Kullanıcı endpoint'leri ───────────────────────────────────────────────

    /** Vedat: BOLA – kullanici sadece kendi siparisine iade talebi açabilir. */
    @PostMapping("/api/refunds")
    @PreAuthorize("@orderPermissionService.canCreateRefund(#request.orderId(), authentication)")
    public ResponseEntity<VedatApiResponse<VedatRefundResponse>> iadetalep(
            @Valid @RequestBody VedatRefundRequest request) {

        VedatGatewayUser user = VedatGatewayUserContextFilter.guncelKullanici();
        VedatRefundResponse response = refundService.iadetalepEt(
                user.userId(), user.email(), request);
        return ResponseEntity.ok(VedatApiResponse.basarili(response));
    }

    @GetMapping("/api/refunds/mine")
    public ResponseEntity<VedatApiResponse<List<VedatRefundResponse>>> benimiadeleri() {
        VedatGatewayUser user = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                refundService.kullanicininiadeleri(user.userId())));
    }

    // ── Admin endpoint'leri ───────────────────────────────────────────────────

    @GetMapping("/api/admin/refunds")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<List<VedatRefundResponse>>> adminIadeler(
            @RequestParam(required = false) RefundStatus status) {
        return ResponseEntity.ok(VedatApiResponse.basarili(
                refundService.adminTumIadeler(status)));
    }

    @PostMapping("/api/admin/refunds/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<VedatRefundResponse>> onayla(
            @PathVariable Long id) {
        VedatGatewayUser admin = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                refundService.adminOnayla(id, admin.email())));
    }

    @PostMapping("/api/admin/refunds/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<VedatRefundResponse>> reddet(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        VedatGatewayUser admin = VedatGatewayUserContextFilter.guncelKullanici();
        String neden = body.getOrDefault("reason", "Belirtilmedi");
        return ResponseEntity.ok(VedatApiResponse.basarili(
                refundService.adminReddet(id, neden, admin.email())));
    }
}
