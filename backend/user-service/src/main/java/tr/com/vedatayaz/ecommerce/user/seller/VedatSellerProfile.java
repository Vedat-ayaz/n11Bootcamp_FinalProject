package tr.com.vedatayaz.ecommerce.user.seller;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.common.enums.SellerStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Satıcı profili entity.
 *
 * Bir kullanıcı satıcı başvurusu yapabilir.
 * Durum akışı: PENDING_APPROVAL → ACTIVE / REJECTED / SUSPENDED
 */
@Entity
@Table(name = "seller_profiles", indexes = {
        @Index(name = "idx_seller_user",   columnList = "user_id"),
        @Index(name = "idx_seller_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatSellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "store_name", nullable = false, length = 128)
    private String storeName;

    @Column(name = "store_slug", nullable = false, unique = true, length = 128)
    private String storeSlug;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "logo_url", length = 512)
    private String logoUrl;

    @Column(name = "contact_email", nullable = false, length = 256)
    private String contactEmail;

    @Column(name = "contact_phone", length = 32)
    private String contactPhone;

    @Column(name = "tax_number", unique = true, length = 64)
    private String taxNumber;

    @Column(name = "tax_document_url", length = 512)
    private String taxDocumentUrl;

    @Column(name = "iban", length = 34)
    private String iban;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Builder.Default
    private SellerStatus status = SellerStatus.PENDING_APPROVAL;

    @Column(name = "commission_rate", nullable = false)
    @Builder.Default
    private BigDecimal commissionRate = BigDecimal.valueOf(10.00);

    @Column(name = "rejection_reason", length = 512)
    private String rejectionReason;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "suspended_at")
    private Instant suspendedAt;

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

    /** Satıcı aktif mi? (Product listeleme vs. için) */
    public boolean aktifMi() {
        return status == SellerStatus.ACTIVE;
    }

    /** Admin: başvuruyu onayla. */
    public void onayla() {
        this.status = SellerStatus.ACTIVE;
        this.approvedAt = Instant.now();
        this.rejectionReason = null;
    }

    /** Admin: başvuruyu reddet. */
    public void reddet(String sebep) {
        this.status = SellerStatus.REJECTED;
        this.rejectionReason = sebep;
    }

    /** Admin: satıcıyı askıya al. */
    public void askiyaAl(String sebep) {
        this.status = SellerStatus.SUSPENDED;
        this.suspendedAt = Instant.now();
        this.rejectionReason = sebep;
    }

    /** Slug oluştur: "Vedat Shop" → "vedat-shop" */
    public static String slugOlustur(String storeName) {
        return storeName.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }
}
