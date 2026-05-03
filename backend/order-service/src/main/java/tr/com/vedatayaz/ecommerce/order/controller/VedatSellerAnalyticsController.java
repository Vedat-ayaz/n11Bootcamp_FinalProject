package tr.com.vedatayaz.ecommerce.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.order.dto.*;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.order.service.VedatAnalyticsService;
import tr.com.vedatayaz.ecommerce.order.service.VedatSellerAnalyticsService;

import java.util.List;

/**
 * Vedat: Satıcıya özel analytics REST API.
 * Sadece kendi verileri görülebilir — ROLE_SELLER.
 */
@RestController
@RequestMapping("/api/seller/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER')")
@Tag(name = "Analytics (Seller)")
public class VedatSellerAnalyticsController {

    private final VedatSellerAnalyticsService sellerAnalyticsService;

    @GetMapping("/summary")
    @Operation(summary = "Satıcı özet metrikleri")
    public VedatApiResponse<VedatAnalyticsSummaryDto> ozet(
            @AuthenticationPrincipal VedatGatewayUser user,
            @RequestParam(defaultValue = "30") int days) {
        return VedatApiResponse.ok(sellerAnalyticsService.sellerOzet(user.userId(), days));
    }

    @GetMapping("/sales-by-day")
    @Operation(summary = "Güne göre satış raporu")
    public VedatApiResponse<List<VedatSalesByDayDto>> gunlukSatislar(
            @AuthenticationPrincipal VedatGatewayUser user,
            @RequestParam(defaultValue = "30") int days) {
        return VedatApiResponse.ok(sellerAnalyticsService.sellerGunlukSatislar(user.userId(), days));
    }

    @GetMapping("/top-products")
    @Operation(summary = "Satıcının en çok satılan ürünleri")
    public VedatApiResponse<List<VedatTopProductDto>> enCokSatilanlar(
            @AuthenticationPrincipal VedatGatewayUser user,
            @RequestParam(defaultValue = "5") int limit) {
        return VedatApiResponse.ok(sellerAnalyticsService.sellerEnCokSatilanlar(user.userId(), limit));
    }
}
