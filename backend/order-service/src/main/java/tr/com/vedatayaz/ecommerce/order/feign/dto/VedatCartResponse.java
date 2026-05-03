package tr.com.vedatayaz.ecommerce.order.feign.dto;

import java.math.BigDecimal;
import java.util.List;

public record VedatCartResponse(
        Long userId,
        List<VedatCartItemResponse> items,
        Integer kalemSayisi,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String appliedCouponCode
) {
    public boolean bos() {
        return items == null || items.isEmpty();
    }
}
