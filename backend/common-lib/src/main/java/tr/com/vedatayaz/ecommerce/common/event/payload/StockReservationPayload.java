package tr.com.vedatayaz.ecommerce.common.event.payload;

import java.util.List;

public record StockReservationPayload(
        Long orderId,
        List<StockLine> lines
) {
    public record StockLine(Long productId, Integer quantity) {}
}
