package tr.com.vedatayaz.ecommerce.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.order.dto.*;
import tr.com.vedatayaz.ecommerce.order.service.VedatAnalyticsService;

import java.util.List;

/**
 * Vedat: Admin Analytics REST API.
 * Tüm endpoint'ler sadece ROLE_ADMIN rolüne açık.
 *
 * GET /api/admin/analytics/summary           → Genel özet
 * GET /api/admin/analytics/sales-by-day      → Güne göre satış
 * GET /api/admin/analytics/top-products      → En çok satılan ürünler
 * GET /api/admin/analytics/order-status      → Durum dağılımı
 */
@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Analytics (Admin)")
public class VedatAdminAnalyticsController {

    private final VedatAnalyticsService analyticsService;

    @GetMapping("/summary")
    @Operation(summary = "Genel özet metrikler")
    public VedatApiResponse<VedatAnalyticsSummaryDto> ozet(
            @RequestParam(defaultValue = "30") int days) {
        return VedatApiResponse.ok(analyticsService.ozet(days));
    }

    @GetMapping("/sales-by-day")
    @Operation(summary = "Güne göre satış raporu")
    public VedatApiResponse<List<VedatSalesByDayDto>> gunlukSatislar(
            @RequestParam(defaultValue = "30") int days) {
        return VedatApiResponse.ok(analyticsService.gunlukSatislar(days));
    }

    @GetMapping("/top-products")
    @Operation(summary = "En çok satılan ürünler")
    public VedatApiResponse<List<VedatTopProductDto>> enCokSatilanlar(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "10") int limit) {
        return VedatApiResponse.ok(analyticsService.enCokSatilanlar(days, limit));
    }

    @GetMapping("/order-status")
    @Operation(summary = "Sipariş durum dağılımı")
    public VedatApiResponse<List<VedatOrderStatusDistributionDto>> statusDagilimi(
            @RequestParam(defaultValue = "30") int days) {
        return VedatApiResponse.ok(analyticsService.statusDagilimi(days));
    }

    @GetMapping("/seller/{sellerId}")
    @Operation(summary = "Belirli bir satıcının özet analitiği")
    public VedatApiResponse<VedatSellerAnalyticsDto> saticiAnalitigi(@PathVariable Long sellerId) {
        return VedatApiResponse.ok(analyticsService.getSellerAnalytics(sellerId));
    }
}
