package tr.com.vedatayaz.ecommerce.cart.coupon;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VedatCouponRepository extends JpaRepository<VedatCoupon, Long> {

    Optional<VedatCoupon> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);
}
