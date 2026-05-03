package tr.com.vedatayaz.ecommerce.order.dto;

import java.math.BigDecimal;

public record VedatOrderItemResponse(
        Long id,
        Long productId,
        String productName,
        String productSku,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal totalPrice,
        Long sellerId,
        BigDecimal commissionRate
) {}
