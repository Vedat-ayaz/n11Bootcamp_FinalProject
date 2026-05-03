package tr.com.vedatayaz.ecommerce.cart.cart;

import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatAddCartItemRequest;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatApplyCouponRequest;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatCartResponse;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatUpdateCartItemRequest;

public interface VedatCartService {

    VedatCartResponse sepetiGetir(Long userId);

    VedatCartResponse uruneEkle(Long userId, VedatAddCartItemRequest request);

    VedatCartResponse miktarGuncelle(Long userId, String cartItemId, VedatUpdateCartItemRequest request);

    VedatCartResponse kalemSil(Long userId, String cartItemId);

    VedatCartResponse temizle(Long userId);

    VedatCartResponse kuponUygula(Long userId, VedatApplyCouponRequest request);

    VedatCartResponse kuponuKaldir(Long userId);
}
