package tr.com.vedatayaz.ecommerce.cart.cart.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatApplyCouponRequest(@NotBlank String code) {}
