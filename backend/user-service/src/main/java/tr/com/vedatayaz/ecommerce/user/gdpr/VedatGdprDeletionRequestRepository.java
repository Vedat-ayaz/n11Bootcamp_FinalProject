package tr.com.vedatayaz.ecommerce.user.gdpr;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VedatGdprDeletionRequestRepository
        extends JpaRepository<VedatGdprDeletionRequest, Long> {

    Optional<VedatGdprDeletionRequest> findByUserIdAndStatus(Long userId, String status);

    List<VedatGdprDeletionRequest> findAllByStatus(String status);
}
