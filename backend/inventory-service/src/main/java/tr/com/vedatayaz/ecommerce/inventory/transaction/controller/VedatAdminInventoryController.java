package tr.com.vedatayaz.ecommerce.inventory.transaction.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryService;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransaction;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransactionType;
import tr.com.vedatayaz.ecommerce.inventory.transaction.dto.VedatInventoryTransactionResponse;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Inventory (Admin)")
public class VedatAdminInventoryController {

    private final VedatInventoryService inventoryService;

    @GetMapping("/transactions")
    @Operation(summary = "Tum stok hareketleri (sayfali)")
    public VedatApiResponse<Page<VedatInventoryTransactionResponse>> tumIslemler(Pageable pageable) {
        return VedatApiResponse.ok(inventoryService.tumIslemler(pageable));
    }

    @GetMapping("/transactions/by-product/{productId}")
    @Operation(summary = "Bir urunun tum hareketleri")
    public VedatApiResponse<Page<VedatInventoryTransactionResponse>> uruneGore(
            @PathVariable Long productId, Pageable pageable) {
        return VedatApiResponse.ok(inventoryService.uruneGoreIslemler(productId, pageable));
    }

    @GetMapping("/transactions/by-order/{orderId}")
    @Operation(summary = "Bir siparise ait hareketler")
    public VedatApiResponse<Page<VedatInventoryTransactionResponse>> siparisGore(
            @PathVariable Long orderId, Pageable pageable) {
        return VedatApiResponse.ok(inventoryService.referansaGoreIslemler("ORDER", orderId, pageable));
    }

    @PostMapping("/{productId}/adjust")
    @Operation(summary = "Manuel stok hareket logu olusturma (Admin/Satici)")
    public VedatApiResponse<Void> adminAdjust(
            @PathVariable Long productId,
            @RequestBody Map<String, Object> req) {
        
        int delta = req.get("delta") != null ? Integer.parseInt(req.get("delta").toString()) : 0;
        String reason = req.get("reason") != null ? req.get("reason").toString() : "Manuel Stok Ayarlama";
        
        inventoryService.kayitOlustur(VedatInventoryTransaction.builder()
                .productId(productId)
                .type(delta >= 0 ? VedatInventoryTransactionType.ADMIN_ADJUSTMENT : VedatInventoryTransactionType.STOCK_OUT)
                .quantity(Math.abs(delta))
                .reason(reason + " (Delta: " + delta + ")")
                .referenceType("MANUAL")
                .referenceId(1L)
                .build());
                
        return VedatApiResponse.ok(null, "Stok hareket logu eklendi");
    }
}
