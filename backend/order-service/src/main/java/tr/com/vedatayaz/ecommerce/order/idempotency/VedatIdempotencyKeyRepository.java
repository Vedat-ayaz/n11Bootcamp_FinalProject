package tr.com.vedatayaz.ecommerce.order.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VedatIdempotencyKeyRepository extends JpaRepository<VedatIdempotencyKey, Long> {
    Optional<VedatIdempotencyKey> findByIdempotencyKey(String idempotencyKey);
}
