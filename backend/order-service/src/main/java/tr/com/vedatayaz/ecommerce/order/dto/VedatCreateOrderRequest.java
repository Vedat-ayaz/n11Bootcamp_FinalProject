package tr.com.vedatayaz.ecommerce.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record VedatCreateOrderRequest(
        @NotNull @Valid VedatShippingAddressRequest shippingAddress,
        String notes
) {}
