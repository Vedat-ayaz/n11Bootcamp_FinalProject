package tr.com.vedatayaz.ecommerce.cart.coupon.dto;

import jakarta.validation.constraints.*;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.math.BigDecimal;
import java.time.Instant;

public record VedatCouponRequest(

        @NotBlank @Size(min = 3, max = 40)
        @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Sadece buyuk harf, rakam, _ ve - kullanilabilir")
        String code,

        @NotNull
        VedatDiscountType discountType,

        @NotNull @DecimalMin(value = "0.01", inclusive = true)
        BigDecimal discountValue,

        @NotNull @DecimalMin("0.0")
        BigDecimal minOrderAmount,

        @PositiveOrZero
        Integer usageLimit,

        @NotNull @Future
        Instant expiresAt,

        Boolean active
) {}
