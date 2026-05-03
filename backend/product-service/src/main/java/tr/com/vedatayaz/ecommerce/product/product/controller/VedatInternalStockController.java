package tr.com.vedatayaz.ecommerce.product.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.product.VedatStockService;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatStockReservationRequest;

/**
 * Vedat: order-service ve payment-service'in cagiracagi internal endpoint'ler.
 * Authentication zorunlu (gateway'den authenticated user header'i ile gecer).
 * Production'da mTLS ile servisler-arasi guvenlik onerilir.
 */
@RestController
@RequestMapping("/api/products/internal")
@RequiredArgsConstructor
@Tag(name = "Stock (Internal)", description = "Vedat: servisler-arasi stok rezervasyonu")
public class VedatInternalStockController {

    private final VedatStockService stockService;
    private final tr.com.vedatayaz.ecommerce.product.product.VedatProductService productService;

    @PostMapping("/reservations")
    @Operation(summary = "Sepet kalemleri icin stok rezervasyonu al")
    public VedatApiResponse<Void> rezervasyonAl(@Valid @RequestBody VedatStockReservationRequest request) {
        stockService.rezervasyonAl(request);
        return VedatApiResponse.ok(null, "Rezervasyon alindi");
    }

    @PostMapping("/reservations/commit")
    @Operation(summary = "Odeme basariliysa rezervasyonu satisa cevir")
    public VedatApiResponse<Void> rezervasyonuOnayla(@Valid @RequestBody VedatStockReservationRequest request) {
        stockService.rezervasyonuSatisaCevir(request);
        return VedatApiResponse.ok(null, "Rezervasyon onaylandi");
    }

    @PostMapping("/reservations/release")
    @Operation(summary = "Odeme basarisiz / iptal -> rezervasyonu serbest birak")
    public VedatApiResponse<Void> rezervasyonuBirak(@Valid @RequestBody VedatStockReservationRequest request) {
        stockService.rezervasyonuSerbestBirak(request);
        return VedatApiResponse.ok(null, "Rezervasyon serbest birakildi");
    }

    @GetMapping("/batch")
    @Operation(summary = "Ürünleri toplu getir (servisler arası)")
    public VedatApiResponse<java.util.List<tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse>> getByIds(
            @RequestParam("ids") java.util.List<Long> ids) {
        return VedatApiResponse.ok(productService.getByIds(ids));
    }
}
