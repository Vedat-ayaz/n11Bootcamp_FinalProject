package tr.com.vedatayaz.ecommerce.cart.coupon.discount;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;

@Component
public class VedatFixedAmountDiscountStrategy implements VedatDiscountStrategy {

    @Override
    public VedatDiscountType type() {
        return VedatDiscountType.FIXED_AMOUNT;
    }

    @Override
    public BigDecimal indirimHesapla(VedatCoupon coupon, BigDecimal subtotal) {
        // Vedat: indirim subtotal'dan buyuk olamaz
        return coupon.getDiscountValue().min(subtotal);
    }
}
