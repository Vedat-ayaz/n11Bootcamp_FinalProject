package tr.com.vedatayaz.ecommerce.order.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VedatOrderRepository extends JpaRepository<VedatOrder, Long> {

    Page<VedatOrder> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<VedatOrder> findByOrderNumber(String orderNumber);

    Optional<VedatOrder> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT o FROM VedatOrder o WHERE o.status = :status AND o.createdAt < :before")
    List<VedatOrder> zamanAsimindakiSiparisler(@Param("status") VedatOrderStatus status,
                                                @Param("before") Instant before);

    Page<VedatOrder> findByStatusOrderByCreatedAtDesc(VedatOrderStatus status, Pageable pageable);

    /** Vedat: BOLA kontrolü – kullanici bu siparişe sahip mi? */
    boolean existsByIdAndUserId(Long id, Long userId);
}
