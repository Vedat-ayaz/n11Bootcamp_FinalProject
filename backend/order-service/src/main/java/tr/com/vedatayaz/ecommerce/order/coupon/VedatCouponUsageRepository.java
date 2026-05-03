package tr.com.vedatayaz.ecommerce.order.coupon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VedatCouponUsageRepository extends JpaRepository<VedatCouponUsage, Long> {

    /** Kullanıcının bu kuponu kaç kez kullandığını döndürür. */
    int countByCouponIdAndUserId(Long couponId, Long userId);

    /** Kullanıcının toplam sipariş sayısı (first-order-only kontrolü için). */
    @Query(value = "SELECT COUNT(*) FROM orders WHERE user_id = :userId AND status != 'CANCELLED'",
           nativeQuery = true)
    long kullanicininToplamSiparisAdedi(@Param("userId") Long userId);
}
