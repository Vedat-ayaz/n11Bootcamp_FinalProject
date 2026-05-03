package tr.com.vedatayaz.ecommerce.cart.cart;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatAddCartItemRequest;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatApplyCouponRequest;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatCartResponse;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.VedatUpdateCartItemRequest;
import tr.com.vedatayaz.ecommerce.cart.cart.model.VedatCart;
import tr.com.vedatayaz.ecommerce.cart.cart.model.VedatCartItem;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCoupon;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatCouponService;
import tr.com.vedatayaz.ecommerce.cart.feign.VedatProductFeignClient;
import tr.com.vedatayaz.ecommerce.cart.feign.dto.VedatProductInfoResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatCartServiceImpl implements VedatCartService {

    private final VedatCartRedisRepository cartRepository;
    private final VedatProductFeignClient productClient;
    private final VedatCouponService couponService;
    private final VedatCartAssembler cartAssembler;

    @Override
    public VedatCartResponse sepetiGetir(Long userId) {
        VedatCart cart = cartRepository.bul(userId).orElseGet(() -> bosSepet(userId));
        return cartAssembler.toResponse(cart);
    }

    @Override
    public VedatCartResponse uruneEkle(Long userId, VedatAddCartItemRequest request) {
        VedatProductInfoResponse urun = urunBilgisiniGetir(request.productId());
        stokKontrolu(urun, request.quantity(), null);

        VedatCart cart = cartRepository.bul(userId).orElseGet(() -> bosSepet(userId));

        // Vedat: ayni urun zaten sepetteyse miktar artir, yoksa yeni kalem ekle
        var mevcut = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(urun.id()))
                .findFirst();

        if (mevcut.isPresent()) {
            VedatCartItem item = mevcut.get();
            int yeniMiktar = item.getQuantity() + request.quantity();
            stokKontrolu(urun, yeniMiktar, item.getQuantity());
            item.setQuantity(yeniMiktar);
            // fiyat snapshot'u tazelenmeli mi? Tazeliyoruz cunku admin fiyat degistirmis olabilir.
            item.setUnitPrice(urun.price());
        } else {
            cart.getItems().add(VedatCartItem.builder()
                    .cartItemId(UUID.randomUUID().toString())
                    .productId(urun.id())
                    .productName(urun.name())
                    .productSlug(urun.slug())
                    .mainImageUrl(urun.mainImageUrl())
                    .unitPrice(urun.price())
                    .quantity(request.quantity())
                    .build());
        }

        cart.setUpdatedAt(Instant.now());
        cartRepository.kaydet(cart);
        log.info("Vedat: sepete urun eklendi - userId={}, productId={}, qty={}",
                userId, request.productId(), request.quantity());
        return cartAssembler.toResponse(cart);
    }

    @Override
    public VedatCartResponse miktarGuncelle(Long userId, String cartItemId, VedatUpdateCartItemRequest request) {
        VedatCart cart = cartRepository.bul(userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CART_NOT_FOUND, "Sepet bos"));

        VedatCartItem item = cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CART_ITEM_NOT_FOUND,
                        "Sepet kalemi bulunamadi: " + cartItemId));

        VedatProductInfoResponse urun = urunBilgisiniGetir(item.getProductId());
        stokKontrolu(urun, request.quantity(), item.getQuantity());

        item.setQuantity(request.quantity());
        item.setUnitPrice(urun.price());

        cart.setUpdatedAt(Instant.now());
        cartRepository.kaydet(cart);
        return cartAssembler.toResponse(cart);
    }

    @Override
    public VedatCartResponse kalemSil(Long userId, String cartItemId) {
        VedatCart cart = cartRepository.bul(userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CART_NOT_FOUND, "Sepet bos"));
        boolean kaldirildi = cart.getItems().removeIf(i -> i.getCartItemId().equals(cartItemId));
        if (!kaldirildi) {
            throw new VedatNotFoundException(VedatErrorCode.CART_ITEM_NOT_FOUND, "Sepet kalemi yok");
        }
        cart.setUpdatedAt(Instant.now());
        cartRepository.kaydet(cart);
        return cartAssembler.toResponse(cart);
    }

    @Override
    public VedatCartResponse temizle(Long userId) {
        cartRepository.sil(userId);
        return cartAssembler.toResponse(bosSepet(userId));
    }

    @Override
    public VedatCartResponse kuponUygula(Long userId, VedatApplyCouponRequest request) {
        VedatCart cart = cartRepository.bul(userId)
                .orElseThrow(() -> new VedatBusinessException(VedatErrorCode.CART_EMPTY, "Once sepete urun ekleyin"));

        if (cart.getItems().isEmpty()) {
            throw new VedatBusinessException(VedatErrorCode.CART_EMPTY, "Sepet bos");
        }

        // Vedat: dogrulama; gecersizse exception firlatir, controller global handler yakalar
        VedatCoupon coupon = couponService.dogrulaVeGetir(request.code(), cart.subtotal());

        cart.setAppliedCouponCode(coupon.getCode());
        cart.setUpdatedAt(Instant.now());
        cartRepository.kaydet(cart);
        return cartAssembler.toResponse(cart);
    }

    @Override
    public VedatCartResponse kuponuKaldir(Long userId) {
        VedatCart cart = cartRepository.bul(userId).orElseGet(() -> bosSepet(userId));
        cart.setAppliedCouponCode(null);
        cart.setUpdatedAt(Instant.now());
        cartRepository.kaydet(cart);
        return cartAssembler.toResponse(cart);
    }

    private VedatCart bosSepet(Long userId) {
        return VedatCart.builder()
                .userId(userId)
                .items(new ArrayList<>())
                .updatedAt(Instant.now())
                .build();
    }

    private VedatProductInfoResponse urunBilgisiniGetir(Long productId) {
        VedatApiResponse<VedatProductInfoResponse> resp = productClient.urunDetayi(productId);
        if (resp == null || resp.data() == null) {
            throw new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND,
                    "Urun bulunamadi: id=" + productId);
        }
        VedatProductInfoResponse urun = resp.data();
        if (!urun.active()) {
            throw new VedatBusinessException(VedatErrorCode.PRODUCT_NOT_ACTIVE,
                    "Urun satisa kapali: " + urun.name());
        }
        return urun;
    }

    private void stokKontrolu(VedatProductInfoResponse urun, int istenenMiktar, Integer mevcutSepetMiktari) {
        // Mevcut sepet miktari guncelleme/ekleme senaryolarinda product.satilabilirStok ile dogrudan
        // kiyaslanir cunku rezervasyon henuz alinmadi. Sepete eklemek "rezerve etmek" anlamina gelmiyor.
        // Sipariş onayinda gercek rezervasyon product-service'te yapilacak.
        if (urun.satilabilirStok() == null) return;
        if (urun.satilabilirStok() < istenenMiktar) {
            throw new VedatBusinessException(VedatErrorCode.INSUFFICIENT_STOCK,
                    "Stok yetersiz. %s urunu icin maksimum %d adet eklenebilir."
                            .formatted(urun.name(), urun.satilabilirStok()));
        }
    }
}
