package tr.com.vedatayaz.ecommerce.auth.token;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;
import tr.com.vedatayaz.ecommerce.common.enums.RevokedReason;

import java.time.Instant;
import java.util.UUID;

/**
 * Vedat: Refresh token entity.
 * V4 ile Refresh Token Rotation + Reuse Detection destegi eklendi.
 *
 * tokenFamilyId   : Ayni login oturumunun tum rotasyonlari ayni family'e aittir.
 *                   Reuse tespitinde tum family revoke edilir → tum cihazlar cikis yapar.
 * replacedByToken : Rotasyon zincirini takip eder (opsiyonel audit).
 * revokedReason   : LOGOUT | ROTATED | REUSE_DETECTED | EXPIRED | ADMIN_REVOKED
 */
@Entity
@Table(name = "refresh_tokens", indexes = {
        @Index(name = "idx_refresh_tokens_token",   columnList = "token",           unique = true),
        @Index(name = "idx_refresh_tokens_family",  columnList = "token_family_id"),
        @Index(name = "idx_refresh_tokens_expires", columnList = "expires_at,revoked")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatRefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private VedatUser owner;

    @Column(name = "token", nullable = false, unique = true, length = 1024)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ---- Rotation alanları (V4) ----

    /**
     * Ayni login oturumunun tum rotasyonlari bu UUID ile gruplanir.
     * Reuse detection'da tum family revoke edilir.
     */
    @Column(name = "token_family_id", nullable = false, length = 36)
    private String tokenFamilyId;

    /**
     * Bu token'in yerine gelen token degeri (audit / chain tracing).
     * Null ise henuz rotate edilmemistir.
     */
    @Column(name = "replaced_by_token", length = 1024)
    private String replacedByToken;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revoked_reason", length = 32)
    private RevokedReason revokedReason;

    /** Token uretildiginde istemcinin IP adresi (IPv4/IPv6 max 45 karakter). */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /** User-Agent header degeri (hangi tarayici/uygulama). */
    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (tokenFamilyId == null) {
            tokenFamilyId = UUID.randomUUID().toString();
        }
    }

    /** Vedat: Token gecerliligi — revoke edilmemis ve suresi dolmamis olmali. */
    public boolean kullanilabilirMi() {
        return !revoked && expiresAt.isAfter(Instant.now());
    }

    /** Vedat: ROTATED olarak revoke et (rotation sirasinda). */
    public void rotasyonlaRevoke(String yeniToken) {
        this.revoked       = true;
        this.revokedAt     = Instant.now();
        this.revokedReason = RevokedReason.ROTATED;
        this.replacedByToken = yeniToken;
    }

    /** Vedat: Reuse saldirisi tespit edildi, tum family icin cagrilir. */
    public void reuseIleRevoke() {
        this.revoked       = true;
        this.revokedAt     = Instant.now();
        this.revokedReason = RevokedReason.REUSE_DETECTED;
    }

    /** Vedat: Normal logout. */
    public void logoutIleRevoke() {
        this.revoked       = true;
        this.revokedAt     = Instant.now();
        this.revokedReason = RevokedReason.LOGOUT;
    }
}
