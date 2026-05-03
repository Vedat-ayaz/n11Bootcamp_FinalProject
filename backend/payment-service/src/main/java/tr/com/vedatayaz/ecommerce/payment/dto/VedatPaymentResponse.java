package tr.com.vedatayaz.ecommerce.payment.dto;

import tr.com.vedatayaz.ecommerce.payment.entity.VedatPaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record VedatPaymentResponse(
        Long id,
        String orderNumber,
        VedatPaymentStatus status,
        BigDecimal amount,
        String currency,
        String htmlContent,
        String callbackToken,
        String iyzicoPaymentId,
        String failureReason,
        Instant createdAt
) {}
