package tr.com.vedatayaz.ecommerce.product.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VedatCategoryRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 150) String slug,
        @Size(max = 500) String description,
        Long parentId,
        Boolean active
) {}
