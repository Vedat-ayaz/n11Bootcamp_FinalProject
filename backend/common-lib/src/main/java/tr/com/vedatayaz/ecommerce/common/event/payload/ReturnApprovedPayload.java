package tr.com.vedatayaz.ecommerce.common.event.payload;

/**
 * Vedat: Admin urun iadesi talebini onayladiginda yayinlanan event.
 * notification-service kullaniciya kargo talimatlarini gonderir.
 */
public record ReturnApprovedPayload(

        Long returnId,
        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        String returnCargoCode,
        String returnInstructions

) {}
