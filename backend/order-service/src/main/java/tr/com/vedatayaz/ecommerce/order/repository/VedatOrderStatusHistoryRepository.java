package tr.com.vedatayaz.ecommerce.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatusHistory;

import java.util.List;

public interface VedatOrderStatusHistoryRepository extends JpaRepository<VedatOrderStatusHistory, Long> {
    List<VedatOrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);
}
