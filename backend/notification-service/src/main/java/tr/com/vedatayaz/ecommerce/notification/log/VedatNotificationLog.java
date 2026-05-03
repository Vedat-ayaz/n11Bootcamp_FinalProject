package tr.com.vedatayaz.ecommerce.notification.log;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.common.enums.NotificationLogStatus;

import java.time.Instant;

/**
 * Vedat: Bildirim gönderim log kaydı.
 * Her gönderim girişimi (başarılı veya başarısız) bu tabloya kaydedilir.
 */
@Entity
@Table(name = "notification_logs", indexes = {
        @Index(name = "idx_notif_logs_user",   columnList = "user_id"),
        @Index(name = "idx_notif_logs_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatNotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "recipient", nullable = false, length = 256)
    private String recipient;

    @Column(name = "channel", nullable = false, length = 16)
    private String channel;

    @Column(name = "topic", nullable = false, length = 64)
    private String topic;

    @Column(name = "template_name", nullable = false, length = 128)
    private String templateName;

    @Column(name = "template_version", nullable = false, length = 16)
    @Builder.Default
    private String templateVersion = "v1";

    @Column(name = "subject", length = 512)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private NotificationLogStatus status = NotificationLogStatus.PENDING;

    @Column(name = "error_message", length = 1024)
    private String errorMessage;

    @Column(name = "correlation_id", length = 64)
    private String correlationId;

    @Column(name = "event_type", length = 128)
    private String eventType;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ── Factory metotlar ─────────────────────────────────────────────

    public static VedatNotificationLog gonderimBaslat(String recipient, String channel,
                                                       String topic, String templateName,
                                                       String templateVersion, String subject,
                                                       Long userId, String correlationId,
                                                       String eventType) {
        return VedatNotificationLog.builder()
                .recipient(recipient)
                .channel(channel)
                .topic(topic)
                .templateName(templateName)
                .templateVersion(templateVersion)
                .subject(subject)
                .userId(userId)
                .correlationId(correlationId)
                .eventType(eventType)
                .status(NotificationLogStatus.PENDING)
                .build();
    }

    public void gonderildi() {
        this.status = NotificationLogStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void basarisiz(String hata) {
        this.status = NotificationLogStatus.FAILED;
        this.errorMessage = hata != null && hata.length() > 1024
                ? hata.substring(0, 1021) + "..." : hata;
    }

    public void atlatildi(String sebep) {
        this.status = NotificationLogStatus.SKIPPED;
        this.errorMessage = sebep;
    }
}
