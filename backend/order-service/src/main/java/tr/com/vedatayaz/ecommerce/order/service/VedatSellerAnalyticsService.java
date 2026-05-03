package tr.com.vedatayaz.ecommerce.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;
import tr.com.vedatayaz.ecommerce.order.dto.*;
import tr.com.vedatayaz.ecommerce.order.repository.VedatAnalyticsRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Vedat: Satıcıya özel analitik servisi.
 * Sadece o satıcının komisyon ve sipariş verilerini sorgular.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VedatSellerAnalyticsService {

    private final VedatAnalyticsRepository analyticsRepository;

    public VedatAnalyticsSummaryDto sellerOzet(Long sellerId, int days) {
        CommissionStatus excluded = CommissionStatus.CANCELLED;

        long totalOrders = analyticsRepository.sellerToplamSiparis(sellerId, excluded);

        BigDecimal totalRevenue = analyticsRepository.sellerToplamCiro(sellerId, excluded);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        BigDecimal totalEarnings = analyticsRepository.sellerToplamKazanc(sellerId, excluded);
        if (totalEarnings == null) totalEarnings = BigDecimal.ZERO;

        BigDecimal avgOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new VedatAnalyticsSummaryDto(
                totalRevenue, totalOrders, avgOrderValue,
                totalOrders, 0L, 0L, 0L, 0L
        );
    }

    public List<VedatSalesByDayDto> sellerGunlukSatislar(Long sellerId, int days) {
        Instant start = LocalDate.now(ZoneOffset.UTC).minusDays(days)
                .atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end = Instant.now();
        List<Object[]> rows = analyticsRepository.sellerGunlukSatislarRaw(sellerId, start, end);
        return rows.stream().map(row -> new VedatSalesByDayDto(
                (String) row[0],
                ((Number) row[1]).longValue(),
                new BigDecimal(row[2].toString()),
                BigDecimal.ZERO,
                new BigDecimal(row[2].toString())
        )).toList();
    }

    public List<VedatTopProductDto> sellerEnCokSatilanlar(Long sellerId, int limit) {
        return analyticsRepository.sellerEnCokSatilanUrunler(sellerId, PageRequest.of(0, limit));
    }
}
