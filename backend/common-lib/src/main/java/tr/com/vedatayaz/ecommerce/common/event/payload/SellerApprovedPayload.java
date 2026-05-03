package tr.com.vedatayaz.ecommerce.common.event.payload;

/**
 * Vedat: Admin satici basvurusunu onayladiginda yayinlanan event.
 * notification-service satici adayina onay e-postası gonderir.
 */
public record SellerApprovedPayload(

        Long sellerId,
        Long userId,
        String userEmail,
        String storeName,
        String approvedByAdminEmail

) {}
