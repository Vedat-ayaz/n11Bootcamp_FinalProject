package tr.com.vedatayaz.ecommerce.cart.coupon.discount;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class VedatDiscountStrategyTest {

    @Test
    @DisplayName("PERCENTAGE strategy %20 indirim hesaplar")
    void percentage_calculator() {
        var strategy = new VedatPercentageDiscountStrategy();
        var coupon = VedatCoupon.builder()
                .discountType(VedatDiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("20"))
                .minOrderAmount(BigDecimal.ZERO)
                .usedCount(0)
                .expiresAt(Instant.now().plusSeconds(3600))
                .active(true)
                .build();

        BigDecimal indirim = strategy.indirimHesapla(coupon, new BigDecimal("1000.00"));

        assertThat(indirim).isEqualByComparingTo("200.00");
    }

    @Test
    @DisplayName("FIXED_AMOUNT strategy subtotal'dan buyuk olamaz")
    void fixed_amount_capped_at_subtotal() {
        var strategy = new VedatFixedAmountDiscountStrategy();
        var coupon = VedatCoupon.builder()
                .discountType(VedatDiscountType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("500"))
                .minOrderAmount(BigDecimal.ZERO)
                .usedCount(0)
                .expiresAt(Instant.now().plusSeconds(3600))
                .active(true)
                .build();

        BigDecimal indirim = strategy.indirimHesapla(coupon, new BigDecimal("100"));

        assertThat(indirim).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("Coupon kullanilabilirMi() suresi gecmisse false doner")
    void kullanilabilir_expired() {
        var coupon = VedatCoupon.builder()
                .active(true)
                .minOrderAmount(BigDecimal.ZERO)
                .usedCount(0)
                .expiresAt(Instant.now().minusSeconds(60))
                .build();

        assertThat(coupon.kullanilabilirMi(new BigDecimal("1000"))).isFalse();
    }

    @Test
    @DisplayName("Coupon usageLimit asilmissa false doner")
    void kullanilabilir_limit_dolu() {
        var coupon = VedatCoupon.builder()
                .active(true)
                .minOrderAmount(BigDecimal.ZERO)
                .usageLimit(10)
                .usedCount(10)
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        assertThat(coupon.kullanilabilirMi(new BigDecimal("1000"))).isFalse();
    }

    @Test
    @DisplayName("Coupon minOrderAmount karsilanmiyorsa false doner")
    void kullanilabilir_min_yetersiz() {
        var coupon = VedatCoupon.builder()
                .active(true)
                .minOrderAmount(new BigDecimal("500"))
                .usedCount(0)
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        assertThat(coupon.kullanilabilirMi(new BigDecimal("100"))).isFalse();
        assertThat(coupon.kullanilabilirMi(new BigDecimal("600"))).isTrue();
    }
}
