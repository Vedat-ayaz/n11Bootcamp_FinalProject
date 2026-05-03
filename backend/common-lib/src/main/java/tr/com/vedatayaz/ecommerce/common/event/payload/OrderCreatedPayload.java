package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreatedPayload(
        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        BigDecimal totalAmount,
        List<OrderItemSnapshot> items
) {
    public record OrderItemSnapshot(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {}
}
