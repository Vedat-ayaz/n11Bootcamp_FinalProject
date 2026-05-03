package tr.com.vedatayaz.ecommerce.order.dto;

import java.math.BigDecimal;

/**
 * Vedat: Admin Analytics – genel özet metrikleri.
 */
public record VedatAnalyticsSummaryDto(
        BigDecimal totalRevenue,
        long totalOrders,
        BigDecimal averageOrderValue,
        long confirmedOrders,
        long pendingPaymentOrders,
        long cancelledOrders,
        long refundedOrders,
        long pendingRefundCount
) {}
