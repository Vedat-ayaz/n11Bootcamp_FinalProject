package tr.com.vedatayaz.ecommerce.cart.coupon.discount;

import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;

/**
 * Vedat: Strategy pattern - her DiscountType icin tek implementasyon.
 * Yeni indirim tipi eklemek icin sadece yeni Strategy yaz, factory'e
 * ekle. Mevcut kod degismez (OCP).
 */
public interface VedatDiscountStrategy {

    VedatDiscountType type();

    BigDecimal indirimHesapla(VedatCoupon coupon, BigDecimal subtotal);
}
