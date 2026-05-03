package tr.com.vedatayaz.ecommerce.cart.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatCartResponse;
import tr.com.vedatayaz.ecommerce.cart.cart.model.VedatCart;
import tr.com.vedatayaz.ecommerce.cart.cart.model.VedatCartItem;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCouponService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vedat: cart aggregate'ini response'a cevirirken indirim hesabini da yapar.
 * SRP: cart service business logic'e odaklansin diye bu calculator ayrildi.
 */
@Component
@RequiredArgsConstructor
public class VedatCartAssembler {

    private final VedatCouponService couponService;

    public VedatCartResponse toResponse(VedatCart cart) {
        BigDecimal subtotal = cart.subtotal();
        BigDecimal discount = BigDecimal.ZERO;

        if (cart.getAppliedCouponCode() != null && !cart.getAppliedCouponCode().isBlank()) {
            try {
                VedatCoupon coupon = couponService.dogrulaVeGetir(cart.getAppliedCouponCode(), subtotal);
                discount = couponService.indirimTutariniHesapla(coupon, subtotal);
            } catch (Exception ignored) {
                // Vedat: kupon artik gecerli degilse sessizce indirimi sifirlayip kullaniciya
                // dogru toplam goster. Frontend cart response'taki appliedCouponCode'u
                // gostermeye devam eder ama discount=0; kullanici tekrar uygulayabilir.
                discount = BigDecimal.ZERO;
            }
        }

        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

        List<VedatCartResponse.VedatCartItemResponse> items = cart.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return new VedatCartResponse(
                cart.getUserId(),
                items,
                cart.kalemSayisi(),
                subtotal,
                discount,
                total,
                cart.getAppliedCouponCode(),
                cart.getUpdatedAt()
        );
    }

    private VedatCartResponse.VedatCartItemResponse toItemResponse(VedatCartItem i) {
        return new VedatCartResponse.VedatCartItemResponse(
                i.getCartItemId(),
                i.getProductId(),
                i.getProductName(),
                i.getProductSlug(),
                i.getMainImageUrl(),
                i.getUnitPrice(),
                i.getQuantity(),
                i.toplamFiyat()
        );
    }
}
