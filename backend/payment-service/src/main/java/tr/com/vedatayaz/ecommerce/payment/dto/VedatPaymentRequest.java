package tr.com.vedatayaz.ecommerce.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record VedatPaymentRequest(
        @NotBlank String orderNumber,
        Long savedCardId,
        String cardHolderName,
        String cardNumber,
        String expireMonth,
        String expireYear,
        @NotBlank String cvc,
        Boolean saveCard,
        String cardAlias
) {}
