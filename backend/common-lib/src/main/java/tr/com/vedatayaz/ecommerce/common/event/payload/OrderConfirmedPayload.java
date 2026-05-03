package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vedat: Siparis odeme sonrasi onaylandiginda yayinlanan event payload'i.
 * Notification servisi bu event'i alarak onay e-postasi gonderir.
 */
public record OrderConfirmedPayload(

        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        String userName,
        BigDecimal totalAmount,
        String currency,
        List<OrderLineItem> items,
        String shippingAddress,
        String estimatedDelivery

) {
    public record OrderLineItem(
            Long productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {}
}
