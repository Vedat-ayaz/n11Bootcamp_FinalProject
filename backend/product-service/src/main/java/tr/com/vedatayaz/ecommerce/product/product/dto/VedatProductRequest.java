package tr.com.vedatayaz.ecommerce.product.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record VedatProductRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 220) String slug,
        @Size(max = 4000) String description,

        @NotNull(message = "Fiyat zorunludur")
        @DecimalMin(value = "0.0", inclusive = false, message = "Fiyat 0'dan buyuk olmali")
        BigDecimal price,

        @NotNull(message = "Stok zorunludur")
        @PositiveOrZero(message = "Stok negatif olamaz")
        Integer stockQuantity,

        @Size(max = 80)
        String brand,

        Long categoryId,

        @Size(max = 150)
        String categorySlug,

        Boolean active,

        List<String> availableColors,
        List<String> availableSizes,

        List<VedatProductImageRequest> images
) {
    @AssertTrue(message = "Kategori seçimi zorunludur")
    public boolean isCategorySelected() {
        return categoryId != null || (categorySlug != null && !categorySlug.isBlank());
    }

    public record VedatProductImageRequest(
            @NotBlank @Size(max = 500) String imageUrl,
            Boolean main
    ) {}
}
