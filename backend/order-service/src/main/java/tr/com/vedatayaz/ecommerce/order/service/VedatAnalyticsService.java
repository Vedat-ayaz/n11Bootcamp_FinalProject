package tr.com.vedatayaz.ecommerce.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.order.dto.*;
import tr.com.vedatayaz.ecommerce.order.refund.VedatRefundRepository;
import tr.com.vedatayaz.ecommerce.order.repository.VedatAnalyticsRepository;
import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vedat: Admin Analytics servisi.
 * Tüm sorgular readOnly transaction ile çalışır, write lock almaz.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VedatAnalyticsService {

    private final VedatAnalyticsRepository analyticsRepository;
    private final VedatRefundRepository    refundRepository;

    /**
     * Son N günlük özet metrikler.
     */
    public VedatAnalyticsSummaryDto ozet(int days) {
        Instant start = LocalDate.now(ZoneOffset.UTC).minusDays(days)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end   = Instant.now();

        BigDecimal totalRevenue = analyticsRepository.toplamCiro(start, end);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        long totalOrders        = analyticsRepository.toplamSiparis(start, end);

        BigDecimal avgOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Durum dağılımından pending/confirmed/cancelled/refunded sayıları
        var dagilim = analyticsRepository.statusDagilimi(start, end);
        long confirmed        = dagilim.stream().filter(d -> "CONFIRMED".equals(d.status()) ||
                "PREPARING".equals(d.status()) || "SHIPPED".equals(d.status()) ||
                "DELIVERED".equals(d.status())).mapToLong(VedatOrderStatusDistributionDto::count).sum();
        long pendingPayment   = dagilim.stream().filter(d -> "PENDING_PAYMENT".equals(d.status())).mapToLong(VedatOrderStatusDistributionDto::count).sum();
        long cancelled        = dagilim.stream().filter(d -> "CANCELLED".equals(d.status())).mapToLong(VedatOrderStatusDistributionDto::count).sum();
        long refunded         = dagilim.stream().filter(d -> "REFUNDED".equals(d.status())).mapToLong(VedatOrderStatusDistributionDto::count).sum();
        long pendingRefund    = refundRepository.findByStatus(RefundStatus.REQUESTED).size();

        return new VedatAnalyticsSummaryDto(
                totalRevenue, totalOrders, avgOrderValue,
                confirmed, pendingPayment, cancelled, refunded, pendingRefund
        );
    }

    /**
     * Güne göre satış raporu.
     */
    public List<VedatSalesByDayDto> gunlukSatislar(int days) {
        Instant start = LocalDate.now(ZoneOffset.UTC).minusDays(days)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end   = Instant.now();

        List<Object[]> rows = analyticsRepository.gunlukSatislarRaw(start, end);
        return rows.stream().map(row -> new VedatSalesByDayDto(
                (String) row[0],
                ((Number) row[1]).longValue(),
                new BigDecimal(row[2].toString()),
                BigDecimal.ZERO,
                new BigDecimal(row[4].toString())
        )).toList();
    }

    /**
     * En çok satılan N ürün.
     */
    public List<VedatTopProductDto> enCokSatilanlar(int days, int limit) {
        Instant start = LocalDate.now(ZoneOffset.UTC).minusDays(days)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end   = Instant.now();
        return analyticsRepository.enCokSatilanUrunler(start, end, PageRequest.of(0, limit));
    }

    /**
     * Sipariş durum dağılımı (yüzdelerle).
     */
    public List<VedatOrderStatusDistributionDto> statusDagilimi(int days) {
        Instant start = LocalDate.now(ZoneOffset.UTC).minusDays(days)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end   = Instant.now();

        var raw    = analyticsRepository.statusDagilimi(start, end);
        long total = raw.stream().mapToLong(VedatOrderStatusDistributionDto::count).sum();

        return raw.stream().map(d -> new VedatOrderStatusDistributionDto(
                d.status(), d.count(),
                total > 0 ? (double) d.count() / total * 100 : 0.0
        )).toList();
    }

    public VedatSellerAnalyticsDto getSellerAnalytics(Long sellerId) {
        log.info("Vedat: Satıcı analitiği getiriliyor — sellerId={}", sellerId);
        CommissionStatus excluded = CommissionStatus.CANCELLED;
        
        try {
            long totalOrders = analyticsRepository.sellerToplamSiparis(sellerId, excluded);
            long totalItems = analyticsRepository.sellerToplamSatilanUrun(sellerId, excluded);
            
            BigDecimal totalRevenue = analyticsRepository.sellerToplamCiro(sellerId, excluded);
            if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
            
            BigDecimal totalEarnings = analyticsRepository.sellerToplamKazanc(sellerId, excluded);
            if (totalEarnings == null) totalEarnings = BigDecimal.ZERO;

            BigDecimal avgOrderValue = totalOrders > 0
                    ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            log.info("Vedat: Analitik başarıyla hesaplandı — orders={}, revenue={}", totalOrders, totalRevenue);
            return new VedatSellerAnalyticsDto(
                    sellerId, totalOrders, totalItems, totalRevenue, totalEarnings, avgOrderValue
            );
        } catch (Exception e) {
            log.error("Vedat: Satıcı analitiği hesaplanırken hata oluştu: {}", e.getMessage(), e);
            throw e;
        }
    }
}
