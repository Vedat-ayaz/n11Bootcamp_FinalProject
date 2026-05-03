package tr.com.vedatayaz.ecommerce.inventory.transaction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.inventory.transaction.dto.VedatInventoryTransactionResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatInventoryServiceImpl implements VedatInventoryService {

    private final VedatInventoryTransactionRepository repository;

    @Override
    @Transactional
    public VedatInventoryTransaction kayitOlustur(VedatInventoryTransaction tx) {
        VedatInventoryTransaction kayitli = repository.save(tx);
        log.info("Vedat: inventory_tx kaydi - id={}, urun={}, type={}, qty={}",
                kayitli.getId(), kayitli.getProductId(), kayitli.getType(), kayitli.getQuantity());
        return kayitli;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VedatInventoryTransactionResponse> tumIslemler(Pageable pageable) {
        return repository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VedatInventoryTransactionResponse> uruneGoreIslemler(Long productId, Pageable pageable) {
        return repository.findByProductIdOrderByCreatedAtDesc(productId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VedatInventoryTransactionResponse> referansaGoreIslemler(String referenceType, Long referenceId, Pageable pageable) {
        return repository.findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(referenceType, referenceId, pageable)
                .map(this::toResponse);
    }

    private VedatInventoryTransactionResponse toResponse(VedatInventoryTransaction tx) {
        return new VedatInventoryTransactionResponse(
                tx.getId(),
                tx.getProductId(),
                tx.getType(),
                tx.getQuantity(),
                tx.getReason(),
                tx.getReferenceType(),
                tx.getReferenceId(),
                tx.getCorrelationId(),
                tx.getCreatedAt()
        );
    }
}
