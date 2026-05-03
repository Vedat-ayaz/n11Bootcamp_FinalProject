package tr.com.vedatayaz.ecommerce.inventory.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VedatInventoryTransactionRepository extends JpaRepository<VedatInventoryTransaction, Long> {

    Page<VedatInventoryTransaction> findByProductIdOrderByCreatedAtDesc(Long productId, Pageable pageable);

    Page<VedatInventoryTransaction> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<VedatInventoryTransaction> findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(
            String referenceType, Long referenceId, Pageable pageable);
}
