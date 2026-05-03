package tr.com.vedatayaz.ecommerce.order.commission;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.util.List;

/**
 * Vedat: Komisyon endpoint'leri.
 *
 * Satıcı:
 *   GET /api/sellers/commissions/summary      → kazanç özeti
 *   GET /api/sellers/commissions              → komisyon listesi
 *
 * Admin:
 *   GET  /api/admin/commissions/{orderId}     → sipariş komisyonları
 *   POST /api/admin/commissions/{orderId}/confirm → komisyonları onayla
 *   POST /api/admin/commissions/{orderId}/cancel  → komisyonları iptal et
 */
@RestController
@RequiredArgsConstructor
public class VedatCommissionController {

    private final VedatCommissionService commissionService;
    private final VedatCommissionRepository commissionRepository;

    // ── Satıcı endpoint'leri ──────────────────────────────────────────

    @GetMapping("/api/sellers/commissions/summary")
    public ResponseEntity<VedatApiResponse<VedatCommissionService.SellerEarningsSummary>> getSummary(
            @RequestHeader("X-Vedat-User-Id") Long sellerId) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                commissionService.kazancOzeti(sellerId)));
    }

    @GetMapping("/api/sellers/commissions")
    public ResponseEntity<VedatApiResponse<List<VedatSellerCommission>>> getMyCommissions(
            @RequestHeader("X-Vedat-User-Id") Long sellerId,
            @RequestParam(required = false) CommissionStatus status) {

        List<VedatSellerCommission> list = status != null
                ? commissionRepository.findAllBySellerIdAndStatus(sellerId, status)
                : commissionRepository.findAllBySellerId(sellerId);

        return ResponseEntity.ok(VedatApiResponse.ok(list));
    }

    // ── Admin endpoint'leri ───────────────────────────────────────────

    @GetMapping("/api/admin/commissions/sellers/{sellerId}/summary")
    public ResponseEntity<VedatApiResponse<VedatCommissionService.SellerEarningsSummary>> getSellerSummaryByAdmin(
            @PathVariable Long sellerId) {
        return ResponseEntity.ok(VedatApiResponse.ok(
                commissionService.kazancOzeti(sellerId)));
    }

    @GetMapping("/api/admin/commissions/{orderId}")
    public ResponseEntity<VedatApiResponse<List<VedatSellerCommission>>> getByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                commissionRepository.findAllByOrderId(orderId)));
    }

    @PostMapping("/api/admin/commissions/{orderId}/confirm")
    public ResponseEntity<VedatApiResponse<String>> confirm(@PathVariable Long orderId) {
        commissionService.komisyonlariOnayla(orderId);
        return ResponseEntity.ok(VedatApiResponse.ok("Komisyonlar onaylandı"));
    }

    @PostMapping("/api/admin/commissions/{orderId}/cancel")
    public ResponseEntity<VedatApiResponse<String>> cancel(@PathVariable Long orderId) {
        commissionService.komisyonlariIptalEt(orderId);
        return ResponseEntity.ok(VedatApiResponse.ok("Komisyonlar iptal edildi"));
    }
}
