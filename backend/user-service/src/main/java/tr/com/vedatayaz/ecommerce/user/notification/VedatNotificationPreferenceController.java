package tr.com.vedatayaz.ecommerce.user.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

/**
 * Vedat: Bildirim tercihleri endpoint'leri.
 *
 * GET  /api/users/me/notification-preferences              → tercihleri getir
 * PUT  /api/users/me/notification-preferences              → tercihleri güncelle
 * GET  /api/internal/notification-preferences/{userId}/check → gönderim kontrolü (Feign)
 */
@RestController
@RequiredArgsConstructor
public class VedatNotificationPreferenceController {

    private final VedatNotificationPreferenceService preferenceService;

    @GetMapping("/api/users/me/notification-preferences")
    public ResponseEntity<VedatApiResponse<VedatNotificationPreference>> getPreferences(
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                preferenceService.tercihleriGetir(userId)));
    }

    @PutMapping("/api/users/me/notification-preferences")
    public ResponseEntity<VedatApiResponse<VedatNotificationPreference>> updatePreferences(
            @RequestHeader("X-Vedat-User-Id") Long userId,
            @RequestBody VedatNotificationPreferenceService.UpdateRequest request) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                preferenceService.tercihleriGuncelle(userId, request),
                "Bildirim tercihleriniz güncellendi"));
    }

    /**
     * Notification-service Feign client'ı için internal endpoint.
     * /api/internal/** gateway'de authn'dan muaf tutulur.
     */
    @GetMapping("/api/internal/notification-preferences/{userId}/check")
    public ResponseEntity<VedatApiResponse<Boolean>> checkPreference(
            @PathVariable Long userId,
            @RequestParam String channel,
            @RequestParam String topic) {

        boolean gonderilmeli = preferenceService.gonderilmeli(userId, channel, topic);
        return ResponseEntity.ok(VedatApiResponse.ok(gonderilmeli));
    }
}
