package tr.com.vedatayaz.ecommerce.order.dto;

import java.math.BigDecimal;

/**
 * Vedat: Admin Analytics – güne göre satış verisi.
 */
public record VedatSalesByDayDto(
        String date,          // "2024-12-25" formatında
        long orderCount,
        BigDecimal revenue,
        BigDecimal refundAmount,
        BigDecimal netRevenue
) {}
