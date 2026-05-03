package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.math.BigDecimal;

/**
 * Vedat: Musteri iade talebinde bulundugunda yayinlanan event payload'i.
 * payment-service bu event'i alarak Iyzico iade API'sini cagirir.
 */
public record RefundRequestedPayload(

        Long refundId,
        Long orderId,
        String orderNumber,
        Long userId,
        String userEmail,
        String iyzicoPaymentId,
        BigDecimal refundAmount,
        String currency,
        String reason

) {}
