package tr.com.vedatayaz.ecommerce.order.dto;

import java.math.BigDecimal;

public record VedatSellerAnalyticsDto(
    Long sellerId,
    long totalOrders,
    long totalItemsSold,
    BigDecimal totalRevenue,
    BigDecimal totalEarnings, // Revenue minus commissions
    BigDecimal averageOrderValue
) {}
