package tr.com.vedatayaz.ecommerce.cart.cart.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VedatCartResponse(
        Long userId,
        List<VedatCartItemResponse> items,
        Integer kalemSayisi,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String appliedCouponCode,
        Instant updatedAt
) implements Serializable {

    public record VedatCartItemResponse(
            String cartItemId,
            Long productId,
            String productName,
            String productSlug,
            String mainImageUrl,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal totalPrice
    ) implements Serializable {}
}
