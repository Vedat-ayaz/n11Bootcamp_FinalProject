package tr.com.vedatayaz.ecommerce.common.event.payload;

/**
 * Vedat: Musteri urun iade (geri gonderim) talebinde bulundugunda yayinlanan event.
 * notification-service admin'e bildirim gonderir.
 */
public record ReturnRequestedPayload(

        Long returnId,
        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        Long productId,
        String productName,
        int quantity,
        String reason,
        String description

) {}
