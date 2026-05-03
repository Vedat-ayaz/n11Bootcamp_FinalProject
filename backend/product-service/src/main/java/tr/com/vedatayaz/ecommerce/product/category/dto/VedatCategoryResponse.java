package tr.com.vedatayaz.ecommerce.product.category.dto;

import java.util.List;

public record VedatCategoryResponse(
        Long id,
        String name,
        String slug,
        String description,
        Long parentId,
        boolean active,
        List<VedatCategoryResponse> children
) {}
