package tr.com.vedatayaz.ecommerce.product.product.dto;

import java.time.LocalDateTime;

public record VedatProductReviewDto(
    Long id,
    Long productId,
    Long userId,
    String userName,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {}
