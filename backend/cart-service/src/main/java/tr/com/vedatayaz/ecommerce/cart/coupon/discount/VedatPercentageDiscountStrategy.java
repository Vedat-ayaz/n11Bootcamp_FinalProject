package tr.com.vedatayaz.ecommerce.cart.coupon.discount;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class VedatPercentageDiscountStrategy implements VedatDiscountStrategy {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public VedatDiscountType type() {
        return VedatDiscountType.PERCENTAGE;
    }

    @Override
    public BigDecimal indirimHesapla(VedatCoupon coupon, BigDecimal subtotal) {
        BigDecimal indirim = subtotal.multiply(coupon.getDiscountValue())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        // Vedat: indirim subtotal'i gecemez
        return indirim.min(subtotal);
    }
}
