package tr.com.vedatayaz.ecommerce.order.returns;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.ReturnStatus;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUserContextFilter;

import java.util.List;
import java.util.Map;

/**
 * Vedat: Ürün İadesi (Return) REST API.
 *
 * POST   /api/returns                        → Ürün iade talebi aç
 * GET    /api/returns/mine                   → Kendi iade taleplerim
 * GET    /api/admin/returns                  → Admin: tüm talepler
 * POST   /api/admin/returns/{id}/approve     → Admin: onayla
 * POST   /api/admin/returns/{id}/reject      → Admin: reddet
 */
@RestController
@RequiredArgsConstructor
public class VedatReturnController {

    private final VedatReturnService returnService;

    @PostMapping("/api/returns")
    public ResponseEntity<VedatApiResponse<VedatReturnResponse>> iadeKargoTalebi(
            @Valid @RequestBody VedatReturnRequest request) {
        VedatGatewayUser user = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.iadeKargoTalebi(user.userId(), user.email(), request)));
    }

    @GetMapping("/api/returns/mine")
    public ResponseEntity<VedatApiResponse<List<VedatReturnResponse>>> benimiadeleri() {
        VedatGatewayUser user = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.kullanicininIadeleri(user.userId())));
    }

    @GetMapping("/api/seller/returns")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<VedatApiResponse<List<VedatReturnResponse>>> saticiIadeleri() {
        VedatGatewayUser seller = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.saticiIadeleri(seller.userId())));
    }

    @GetMapping("/api/admin/returns")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<List<VedatReturnResponse>>> adminIadeler(
            @RequestParam(required = false) ReturnStatus status) {
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.adminTumIadeler(status)));
    }

    @PostMapping("/api/admin/returns/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<VedatReturnResponse>> onayla(
            @PathVariable Long id) {
        VedatGatewayUser admin = VedatGatewayUserContextFilter.guncelKullanici();
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.adminOnayla(id, admin.email())));
    }

    @PostMapping("/api/admin/returns/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VedatApiResponse<VedatReturnResponse>> reddet(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String neden = body.getOrDefault("reason", "Belirtilmedi");
        return ResponseEntity.ok(VedatApiResponse.basarili(
                returnService.adminReddet(id, neden)));
    }
}
