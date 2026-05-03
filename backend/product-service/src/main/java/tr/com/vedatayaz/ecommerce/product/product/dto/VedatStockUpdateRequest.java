package tr.com.vedatayaz.ecommerce.product.product.dto;

import jakarta.validation.constraints.NotNull;

public record VedatStockUpdateRequest(
        @NotNull Integer yeniStokMiktari,
        String aciklama
) {}
