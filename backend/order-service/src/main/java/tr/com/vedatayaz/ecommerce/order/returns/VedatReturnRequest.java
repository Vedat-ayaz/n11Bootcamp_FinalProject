package tr.com.vedatayaz.ecommerce.order.returns;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VedatReturnRequest(

        @NotNull
        Long orderId,

        @NotNull
        Long orderItemId,

        @NotNull
        @Min(1)
        Integer quantity,

        @NotBlank
        @Size(max = 64)
        String reason,

        @Size(max = 512)
        String description
) {}
