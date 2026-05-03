package tr.com.vedatayaz.ecommerce.payment.dto;

import java.time.Instant;

public record VedatSavedPaymentCardResponse(
        Long id,
        String alias,
        String cardHolderName,
        String maskedCardNumber,
        String expireMonth,
        String expireYear,
        String cardBrand,
        boolean defaultCard,
        Instant createdAt
) {}
