package tr.com.vedatayaz.ecommerce.inventory.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tr.com.vedatayaz.ecommerce.inventory.transaction.dto.VedatInventoryTransactionResponse;

public interface VedatInventoryService {

    VedatInventoryTransaction kayitOlustur(VedatInventoryTransaction tx);

    Page<VedatInventoryTransactionResponse> tumIslemler(Pageable pageable);

    Page<VedatInventoryTransactionResponse> uruneGoreIslemler(Long productId, Pageable pageable);

    Page<VedatInventoryTransactionResponse> referansaGoreIslemler(String referenceType, Long referenceId, Pageable pageable);
}
