package tr.com.vedatayaz.ecommerce.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.order.dto.VedatCreateOrderRequest;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;
import tr.com.vedatayaz.ecommerce.order.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.order.service.VedatOrderService;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders")
public class VedatOrderController {

    private final VedatOrderService orderService;

    @PostMapping
    @Operation(summary = "Sepetten sipariş oluştur")
    public ResponseEntity<VedatApiResponse<VedatOrderResponse>> siparisOlustur(
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatCreateOrderRequest request) {
        var response = orderService.siparisOlustur(user.userId(), user.email(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(response, "Sipariş oluşturuldu"));
    }

    @GetMapping
    @Operation(summary = "Siparişlerim")
    public VedatApiResponse<VedatPagedResponse<VedatOrderResponse>> siparislerim(
            @AuthenticationPrincipal VedatGatewayUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return VedatApiResponse.ok(orderService.siparislerim(user.userId(), pageable));
    }

    /** Vedat: BOLA – kullanici sadece kendi siparisini gorebilir. */
    @GetMapping("/{id}")
    @Operation(summary = "Sipariş detayı")
    @PreAuthorize("@orderPermissionService.canViewOrder(#id, authentication)")
    public VedatApiResponse<VedatOrderResponse> siparisDetay(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long id) {
        return VedatApiResponse.ok(orderService.siparisDetay(id, user.userId()));
    }

    /** Vedat: BOLA – kullanici sadece kendi siparisini iptal edebilir. */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Sipariş iptal et")
    @PreAuthorize("@orderPermissionService.canCancelOrder(#id, authentication)")
    public VedatApiResponse<Void> siparisIptal(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Müşteri talebi") String neden) {
        orderService.siparisIptal(id, user.userId(), neden);
        return VedatApiResponse.ok(null, "Sipariş iptal edildi");
    }
}

