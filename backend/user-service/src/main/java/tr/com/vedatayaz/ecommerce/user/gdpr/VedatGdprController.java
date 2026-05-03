package tr.com.vedatayaz.ecommerce.user.gdpr;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserProfile;

import java.util.List;

/**
 * Vedat: GDPR endpoint'leri.
 *
 * Kullanıcı:
 *   POST /api/users/me/gdpr/delete-request     → hesap silme talebi
 *   GET  /api/users/me/gdpr/data-export        → veri dışa aktarma (Art. 20)
 *
 * Admin:
 *   GET  /api/admin/gdpr/requests              → bekleyen talepler
 */
@RestController
@RequiredArgsConstructor
public class VedatGdprController {

    private final VedatGdprService gdprService;

    /** Kullanıcı hesap silme talebinde bulunur. */
    @PostMapping("/api/users/me/gdpr/delete-request")
    public ResponseEntity<VedatApiResponse<VedatGdprDeletionRequest>> requestDeletion(
            @RequestHeader("X-Vedat-User-Id") Long userId,
            @RequestParam(required = false, defaultValue = "Kullanıcı talebi") String reason) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                gdprService.silmeTalebiOlustur(userId, reason),
                "Hesap silme talebiniz işleme alındı. Kişisel verileriniz anonimleştirildi."));
    }

    /** Kullanıcı kendi verilerini dışa aktarır (GDPR Art. 20). */
    @GetMapping("/api/users/me/gdpr/data-export")
    public ResponseEntity<VedatApiResponse<VedatUserProfile>> exportData(
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        return ResponseEntity.ok(VedatApiResponse.ok(gdprService.veriGetir(userId)));
    }

    /** Admin: bekleyen GDPR taleplerini listele. */
    @GetMapping("/api/admin/gdpr/requests")
    public ResponseEntity<VedatApiResponse<List<VedatGdprDeletionRequest>>> getPendingRequests() {
        return ResponseEntity.ok(VedatApiResponse.ok(gdprService.bekleyenleriListele()));
    }
}
