package tr.com.vedatayaz.ecommerce.order.feign.dto;

import java.math.BigDecimal;

public record VedatProductInternalResponse(
    Long id,
    String name,
    BigDecimal price,
    Long sellerId,
    BigDecimal commissionRate
) {}
