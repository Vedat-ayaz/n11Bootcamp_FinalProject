package tr.com.vedatayaz.ecommerce.order.returns;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.common.enums.ReturnStatus;

import java.util.List;
import java.util.Optional;

public interface VedatReturnRepository extends JpaRepository<VedatReturn, Long> {

    List<VedatReturn> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<VedatReturn> findByStatus(ReturnStatus status);

    Optional<VedatReturn> findByIdAndUserId(Long id, Long userId);

    boolean existsByOrderItemIdAndStatusIn(Long orderItemId, List<ReturnStatus> statuses);

    @org.springframework.data.jpa.repository.Query(
        "SELECT r FROM VedatReturn r WHERE r.orderItem.sellerId = :sellerId ORDER BY r.createdAt DESC")
    List<VedatReturn> findBySellerIdOrderByCreatedAtDesc(@org.springframework.data.repository.query.Param("sellerId") Long sellerId);
}
