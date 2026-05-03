package tr.com.vedatayaz.ecommerce.cart.coupon;

import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponRequest;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponResponse;

import java.math.BigDecimal;
import java.util.List;

public interface VedatCouponService {

    VedatCoupon dogrulaVeGetir(String code, BigDecimal subtotal);

    BigDecimal indirimTutariniHesapla(VedatCoupon coupon, BigDecimal subtotal);

    /** Order PAID olunca cagrilir, kupon usedCount artirilir. */
    void kullanimiKaydet(String code);

    // Admin
    VedatCouponResponse olustur(VedatCouponRequest request);
    VedatCouponResponse guncelle(Long id, VedatCouponRequest request);
    void sil(Long id);
    List<VedatCouponResponse> tumKuponlar();
    VedatCouponResponse toggleAktiflik(Long id);
}
