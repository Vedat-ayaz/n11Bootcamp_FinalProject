package tr.com.vedatayaz.ecommerce.order.commission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.math.BigDecimal;
import java.util.List;

public interface VedatCommissionRepository extends JpaRepository<VedatSellerCommission, Long> {

    List<VedatSellerCommission> findAllByOrderId(Long orderId);

    List<VedatSellerCommission> findAllBySellerId(Long sellerId);

    List<VedatSellerCommission> findAllBySellerIdAndStatus(Long sellerId, CommissionStatus status);

    /** Satıcının toplam kazancı (ödenmiş). */
    @Query("SELECT SUM(c.sellerEarning) FROM VedatSellerCommission c " +
           "WHERE c.sellerId = :sellerId AND c.status = :status")
    BigDecimal toplamOdenenKazanc(@Param("sellerId") Long sellerId, @Param("status") CommissionStatus status);

    /** Satıcının bekleyen kazancı. */
    @Query("SELECT SUM(c.sellerEarning) FROM VedatSellerCommission c " +
           "WHERE c.sellerId = :sellerId AND c.status IN (:statuses)")
    BigDecimal bekleyenKazanc(@Param("sellerId") Long sellerId, @Param("statuses") List<CommissionStatus> statuses);
}
