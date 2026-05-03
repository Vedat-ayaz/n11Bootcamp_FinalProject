package tr.com.vedatayaz.ecommerce.order.refund;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record VedatRefundRequest(

        @NotNull
        Long orderId,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal refundAmount,

        @NotBlank
        @Size(max = 128)
        String reason,

        @Size(max = 512)
        String description
) {}
