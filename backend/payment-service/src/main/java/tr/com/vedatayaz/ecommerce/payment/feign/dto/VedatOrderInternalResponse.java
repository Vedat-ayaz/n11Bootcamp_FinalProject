package tr.com.vedatayaz.ecommerce.payment.feign.dto;

import java.math.BigDecimal;
import java.util.List;

/** Vedat: Order-service'ten gelen sipariş detayı — payment service kullanımı için. */
public record VedatOrderInternalResponse(
    String orderNumber,
    BigDecimal totalAmount,
    String status,
    String shippingFullName,
    String shippingPhone,
    String shippingAddressLine,
    String shippingCity,
    String shippingDistrict,
    List<OrderItemSnapshot> items
) {
    public record OrderItemSnapshot(
        Long id,
        Long productId,
        String productName,
        String productSku,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal totalPrice
    ) {}
}
