package tr.com.vedatayaz.ecommerce.inventory.transaction.dto;

import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransactionType;

import java.time.Instant;

public record VedatInventoryTransactionResponse(
        Long id,
        Long productId,
        VedatInventoryTransactionType type,
        Integer quantity,
        String reason,
        String referenceType,
        Long referenceId,
        String correlationId,
        Instant createdAt
) {}
