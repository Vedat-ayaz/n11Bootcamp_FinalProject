package tr.com.vedatayaz.ecommerce.payment.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface VedatIdempotencyKeyRepository extends JpaRepository<VedatIdempotencyKey, Long> {

    Optional<VedatIdempotencyKey> findByIdempotencyKey(String key);

    @Modifying
    @Transactional
    @Query("DELETE FROM VedatIdempotencyKey k WHERE k.expiresAt < :now AND k.status != 'PROCESSING'")
    int suresiDolanlariSil(@Param("now") Instant now);
}
