package tr.com.vedatayaz.ecommerce.product.product.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public record VedatProductDetailResponse(
        Long id,
        String name,
        String slug,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        Integer reservedStock,
        Integer satilabilirStok,
        String brand,
        Long categoryId,
        String categoryName,
        String categorySlug,
        List<VedatProductImageResponse> images,
        boolean active,
        Long sellerId,
        List<String> availableColors,
        List<String> availableSizes
) implements Serializable {

    public record VedatProductImageResponse(
            Long id,
            String imageUrl,
            String storageKey,
            String contentType,
            Long sizeBytes,
            boolean main
    ) implements Serializable {}
}
