package tr.com.vedatayaz.ecommerce.product.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * Vedat: order-service'in stok rezervasyonu icin kullandigi internal DTO.
 * Bir siparisin tum urunleri tek atomik islemde rezerve edilir.
 */
public record VedatStockReservationRequest(

        @NotNull
        Long orderId,

        @NotEmpty
        @Valid
        List<Kalem> kalemler

) {
    public record Kalem(
            @NotNull Long productId,
            @NotNull @Positive Integer quantity
    ) {}
}
