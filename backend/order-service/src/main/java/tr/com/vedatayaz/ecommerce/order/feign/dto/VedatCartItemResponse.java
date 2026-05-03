package tr.com.vedatayaz.ecommerce.order.feign.dto;

import java.math.BigDecimal;

public record VedatCartItemResponse(
        String cartItemId,
        Long productId,
        String productName,
        String productSlug,
        String mainImageUrl,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal totalPrice
) {}
