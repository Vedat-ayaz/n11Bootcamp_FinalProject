package tr.com.vedatayaz.ecommerce.user.notification;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Vedat: Kullanıcı bildirim tercihleri.
 *
 * Her kullanıcı için tek kayıt (1-1 ilişki ile user_id).
 * Notification-service bu bilgiyi kontrol ederek gönderim yapar.
 */
@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    // ── Kanal Tercihleri ──────────────────────────────────────────────

    @Column(name = "email_enabled", nullable = false)
    @Builder.Default
    private boolean emailEnabled = true;

    @Column(name = "sms_enabled", nullable = false)
    @Builder.Default
    private boolean smsEnabled = false;

    @Column(name = "push_enabled", nullable = false)
    @Builder.Default
    private boolean pushEnabled = true;

    // ── Konu Tercihleri ───────────────────────────────────────────────

    /** Sipariş durumu güncellemeleri (zorunlu — kapatılamaz önerilir ama kapatılabilir) */
    @Column(name = "order_updates", nullable = false)
    @Builder.Default
    private boolean orderUpdates = true;

    /** Promosyon ve kampanya bildirimleri */
    @Column(name = "promotions", nullable = false)
    @Builder.Default
    private boolean promotions = true;

    /** Güvenlik uyarıları (login, şifre değişikliği) */
    @Column(name = "security_alerts", nullable = false)
    @Builder.Default
    private boolean securityAlerts = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // ── Domain metotları ──────────────────────────────────────────────

    /**
     * Belirtilen bildirim tipini göndermek gerekiyor mu?
     *
     * @param channel    "EMAIL", "SMS", "PUSH"
     * @param topic      "ORDER_UPDATES", "PROMOTIONS", "SECURITY_ALERTS"
     */
    public boolean gonderilmeli(String channel, String topic) {
        boolean kanalAcik = switch (channel.toUpperCase()) {
            case "EMAIL" -> emailEnabled;
            case "SMS"   -> smsEnabled;
            case "PUSH"  -> pushEnabled;
            default      -> false;
        };

        if (!kanalAcik) return false;

        return switch (topic.toUpperCase()) {
            case "ORDER_UPDATES"   -> orderUpdates;
            case "PROMOTIONS"      -> promotions;
            case "SECURITY_ALERTS" -> securityAlerts;
            default                -> true; // Bilinmeyen topic → gönder
        };
    }
}
