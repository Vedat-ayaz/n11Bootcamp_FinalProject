package tr.com.vedatayaz.ecommerce.order.dto;

import java.math.BigDecimal;

/**
 * Vedat: Admin Analytics – en çok satılan ürünler.
 */
public record VedatTopProductDto(
        Long productId,
        String productName,
        long soldQuantity,
        BigDecimal revenue
) {}
