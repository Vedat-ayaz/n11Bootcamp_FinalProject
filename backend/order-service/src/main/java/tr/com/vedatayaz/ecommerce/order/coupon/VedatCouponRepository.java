package tr.com.vedatayaz.ecommerce.order.coupon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface VedatCouponRepository extends JpaRepository<VedatCoupon, Long> {

    Optional<VedatCoupon> findByCodeAndActiveTrue(String code);

    /**
     * Toplam kullanım sayısını döndürür (max_uses kontrolü için).
     */
    @Query("SELECT COUNT(u) FROM VedatCouponUsage u WHERE u.coupon.id = :couponId")
    long toplamKullanimSayisi(@Param("couponId") Long couponId);
}
