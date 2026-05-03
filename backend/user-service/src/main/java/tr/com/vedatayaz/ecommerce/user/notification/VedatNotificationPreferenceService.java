package tr.com.vedatayaz.ecommerce.user.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Vedat: Bildirim tercihleri servis katmanı.
 *
 * Kullanıcı tercihini görüntüler ve günceller.
 * Tercih yoksa varsayılan tercihlerle otomatik oluşturulur (lazy init).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatNotificationPreferenceService {

    private final VedatNotificationPreferenceRepository repository;

    /** Tercihleri getir (yoksa varsayılan oluştur). */
    @Transactional
    public VedatNotificationPreference tercihleriGetir(Long userId) {
        return repository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Vedat: Bildirim tercihi bulunamadı, varsayılan oluşturuluyor — userId={}", userId);
                    return repository.save(VedatNotificationPreference.builder()
                            .userId(userId)
                            .build());
                });
    }

    /** Tercihleri güncelle. */
    @Transactional
    public VedatNotificationPreference tercihleriGuncelle(Long userId, UpdateRequest req) {
        VedatNotificationPreference pref = tercihleriGetir(userId);

        if (req.emailEnabled() != null)    pref.setEmailEnabled(req.emailEnabled());
        if (req.smsEnabled() != null)      pref.setSmsEnabled(req.smsEnabled());
        if (req.pushEnabled() != null)     pref.setPushEnabled(req.pushEnabled());
        if (req.orderUpdates() != null)    pref.setOrderUpdates(req.orderUpdates());
        if (req.promotions() != null)      pref.setPromotions(req.promotions());
        if (req.securityAlerts() != null)  pref.setSecurityAlerts(req.securityAlerts());

        VedatNotificationPreference saved = repository.save(pref);
        log.info("Vedat: Bildirim tercihleri güncellendi — userId={}", userId);
        return saved;
    }

    /**
     * Notification-service tarafından çağrılır: gönderim yapılmalı mı?
     * Internal endpoint → Feign client kullanır.
     */
    @Transactional(readOnly = true)
    public boolean gonderilmeli(Long userId, String channel, String topic) {
        return repository.findByUserId(userId)
                .map(p -> p.gonderilmeli(channel, topic))
                .orElse(true); // Tercih yoksa → gönder
    }

    // ── DTO ───────────────────────────────────────────────────────────

    public record UpdateRequest(
            Boolean emailEnabled,
            Boolean smsEnabled,
            Boolean pushEnabled,
            Boolean orderUpdates,
            Boolean promotions,
            Boolean securityAlerts
    ) {}
}
