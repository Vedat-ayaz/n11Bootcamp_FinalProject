package tr.com.vedatayaz.ecommerce.cart.coupon.dto;

import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;
import java.time.Instant;

public record VedatCouponResponse(
        Long id,
        String code,
        VedatDiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minOrderAmount,
        Integer usageLimit,
        Integer usedCount,
        Instant expiresAt,
        boolean active
) {}
