package tr.com.vedatayaz.ecommerce.auth.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;
import tr.com.vedatayaz.ecommerce.common.enums.RevokedReason;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VedatRefreshTokenRepository extends JpaRepository<VedatRefreshToken, Long> {

    Optional<VedatRefreshToken> findByToken(String token);

    /** Vedat: Reuse detection — ayni family'deki tum token'lari getir. */
    List<VedatRefreshToken> findAllByTokenFamilyId(String tokenFamilyId);

    /** Vedat: Normal logout / password reset — kullanicinin tum aktif oturumlarini revoke et. */
    @Modifying
    @Transactional
    @Query("""
           UPDATE VedatRefreshToken r
           SET r.revoked = true,
               r.revokedAt = :now,
               r.revokedReason = :reason
           WHERE r.owner = :user
             AND r.revoked = false
           """)
    void tumOturumlariRevokeEt(@Param("user") VedatUser user,
                               @Param("now") Instant now,
                               @Param("reason") RevokedReason reason);

    /**
     * Vedat: Reuse attack — belirli bir family'nin TUM token'larini revoke et
     * (aktif + onceki rotasyonlar dahil).
     */
    @Modifying
    @Transactional
    @Query("""
           UPDATE VedatRefreshToken r
           SET r.revoked = true,
               r.revokedAt = :now,
               r.revokedReason = :reason
           WHERE r.tokenFamilyId = :familyId
           """)
    void familyiRevokeEt(@Param("familyId") String familyId,
                         @Param("now") Instant now,
                         @Param("reason") RevokedReason reason);

    /** Vedat: Scheduler — suresi dolmus token'lari temizle (DB kirliligi onler). */
    @Modifying
    @Transactional
    @Query("DELETE FROM VedatRefreshToken r WHERE r.expiresAt < :limit")
    int suresiDolanlariSil(@Param("limit") Instant limit);
}
