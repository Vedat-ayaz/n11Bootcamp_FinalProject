package tr.com.vedatayaz.ecommerce.cart.cart.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.cart.cart.VedatCartService;
import tr.com.vedatayaz.ecommerce.cart.cart.dto.*;
import tr.com.vedatayaz.ecommerce.cart.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Vedat: kullanici sepet yonetimi")
public class VedatCartController {

    private final VedatCartService cartService;

    @GetMapping
    @Operation(summary = "Aktif sepeti getir")
    public VedatApiResponse<VedatCartResponse> sepet(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(cartService.sepetiGetir(user.userId()));
    }

    @PostMapping("/items")
    @Operation(summary = "Sepete urun ekle")
    public VedatApiResponse<VedatCartResponse> uruneEkle(
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatAddCartItemRequest request) {
        return VedatApiResponse.ok(cartService.uruneEkle(user.userId(), request), "Urun sepete eklendi");
    }

    @PutMapping("/items/{cartItemId}")
    @Operation(summary = "Sepet kalemi miktarini guncelle")
    public VedatApiResponse<VedatCartResponse> miktarGuncelle(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable String cartItemId,
            @Valid @RequestBody VedatUpdateCartItemRequest request) {
        return VedatApiResponse.ok(cartService.miktarGuncelle(user.userId(), cartItemId, request));
    }

    @DeleteMapping("/items/{cartItemId}")
    @Operation(summary = "Sepetten kalem cikar")
    public VedatApiResponse<VedatCartResponse> kalemSil(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable String cartItemId) {
        return VedatApiResponse.ok(cartService.kalemSil(user.userId(), cartItemId), "Urun sepetten kaldirildi");
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Sepeti tamamen temizle")
    public VedatApiResponse<VedatCartResponse> temizle(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(cartService.temizle(user.userId()), "Sepet temizlendi");
    }

    @PostMapping("/apply-coupon")
    @Operation(summary = "Kupon uygula")
    public VedatApiResponse<VedatCartResponse> kuponUygula(
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatApplyCouponRequest request) {
        return VedatApiResponse.ok(cartService.kuponUygula(user.userId(), request), "Kupon uygulandi");
    }

    @DeleteMapping("/remove-coupon")
    @Operation(summary = "Uygulanan kuponu kaldir")
    public VedatApiResponse<VedatCartResponse> kuponuKaldir(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(cartService.kuponuKaldir(user.userId()), "Kupon kaldirildi");
    }
}
