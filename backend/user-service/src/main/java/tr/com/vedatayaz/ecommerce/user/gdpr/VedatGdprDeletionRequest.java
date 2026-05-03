package tr.com.vedatayaz.ecommerce.user.gdpr;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Vedat: GDPR silme talebi entity.
 * KVKK kapsamında "Unutulma Hakkı" talepleri burada izlenir.
 */
@Entity
@Table(name = "gdpr_deletion_requests", indexes = {
        @Index(name = "idx_gdpr_requests_user",   columnList = "user_id"),
        @Index(name = "idx_gdpr_requests_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatGdprDeletionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "requested_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant requestedAt = Instant.now();

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private String status = "PENDING"; // PENDING, COMPLETED, REJECTED

    @Column(name = "reason", length = 512)
    private String reason;

    @Column(name = "processed_by", length = 64)
    private String processedBy;

    public void tamamlandi(String islemYapan) {
        this.status = "COMPLETED";
        this.processedAt = Instant.now();
        this.processedBy = islemYapan;
    }

    public void reddedildi(String sebep) {
        this.status = "REJECTED";
        this.processedAt = Instant.now();
        this.reason = sebep;
    }
}
