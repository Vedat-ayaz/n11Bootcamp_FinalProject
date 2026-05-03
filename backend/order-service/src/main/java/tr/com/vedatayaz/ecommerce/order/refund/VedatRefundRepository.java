package tr.com.vedatayaz.ecommerce.order.refund;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;

import java.util.List;
import java.util.Optional;

public interface VedatRefundRepository extends JpaRepository<VedatRefund, Long> {

    List<VedatRefund> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<VedatRefund> findByStatus(RefundStatus status);

    Optional<VedatRefund> findByIdAndUserId(Long id, Long userId);

    boolean existsByOrderIdAndStatusIn(Long orderId, List<RefundStatus> statuses);

    /** Vedat: BOLA kontrolü – kullanici bu iade kaydına sahip mi? */
    boolean existsByIdAndUserId(Long id, Long userId);
}
