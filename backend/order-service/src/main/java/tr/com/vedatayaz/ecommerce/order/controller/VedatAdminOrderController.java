package tr.com.vedatayaz.ecommerce.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.order.service.VedatOrderService;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Orders (Admin)")
public class VedatAdminOrderController {

    private final VedatOrderService orderService;

    @GetMapping
    @Operation(summary = "Tüm siparişleri listele")
    public VedatApiResponse<VedatPagedResponse<VedatOrderResponse>> tumSiparisler(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return VedatApiResponse.ok(orderService.tumSiparisler(status, pageable));
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Sipariş numarasıyla bul")
    public VedatApiResponse<VedatOrderResponse> siparisBul(@PathVariable String orderNumber) {
        return VedatApiResponse.ok(orderService.siparisBul(orderNumber));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Sipariş durumunu güncelle")
    public VedatApiResponse<Void> durumGuncelle(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal VedatGatewayUser user) {
        String status = body.get("status");
        String neden  = body.getOrDefault("neden", "");
        orderService.adminDurumGuncelle(id, status, neden, user.email());
        return VedatApiResponse.ok(null, "Durum güncellendi");
    }
}
