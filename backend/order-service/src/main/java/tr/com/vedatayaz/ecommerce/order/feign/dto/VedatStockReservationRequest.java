package tr.com.vedatayaz.ecommerce.order.feign.dto;

import java.util.List;

public record VedatStockReservationRequest(
        Long orderId,
        List<Kalem> kalemler
) {
    public record Kalem(Long productId, Integer quantity) {}
}
