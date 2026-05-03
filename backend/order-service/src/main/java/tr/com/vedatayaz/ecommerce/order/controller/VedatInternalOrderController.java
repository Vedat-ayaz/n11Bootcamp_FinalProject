package tr.com.vedatayaz.ecommerce.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;
import tr.com.vedatayaz.ecommerce.order.service.VedatOrderService;

@RestController
@RequestMapping("/api/internal/orders")
@RequiredArgsConstructor
@Tag(name = "Orders (Internal)")
public class VedatInternalOrderController {

    private final VedatOrderService orderService;

    @PostMapping("/{orderNumber}/payment-confirmed")
    @Operation(summary = "Ödeme onaylandı bildirimi (payment-service'ten)")
    public VedatApiResponse<Void> odemeOnaylandi(@PathVariable String orderNumber) {
        orderService.odemeOnaylandi(orderNumber);
        return VedatApiResponse.ok(null);
    }

    @PostMapping("/{orderNumber}/payment-failed")
    @Operation(summary = "Ödeme başarısız bildirimi (payment-service'ten)")
    public VedatApiResponse<Void> odemeBasarisiz(
            @PathVariable String orderNumber,
            @RequestParam(required = false, defaultValue = "Ödeme başarısız") String neden) {
        orderService.odemeBasarisiz(orderNumber, neden);
        return VedatApiResponse.ok(null);
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Sipariş numarasıyla bul (servisler arası)")
    public VedatApiResponse<VedatOrderResponse> siparisBul(@PathVariable String orderNumber) {
        return VedatApiResponse.ok(orderService.siparisBul(orderNumber));
    }
}
