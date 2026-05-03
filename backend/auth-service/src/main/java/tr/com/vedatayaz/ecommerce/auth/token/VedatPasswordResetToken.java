package tr.com.vedatayaz.ecommerce.auth.token;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;

import java.time.Instant;

@Entity
@Table(name = "password_reset_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatPasswordResetToken {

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

    @Column(name = "used", nullable = false)
    private boolean used;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public boolean gecerliMi() {
        return !used && expiresAt.isAfter(Instant.now());
    }
}
