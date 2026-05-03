package tr.com.vedatayaz.ecommerce.cart.feign.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Vedat: product-service detail response'unun bizim ihtiyacimiz olan alt-kumesi.
 * Diger alanlar @JsonIgnoreProperties ile gormezden gelinir.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record VedatProductInfoResponse(
        Long id,
        String name,
        String slug,
        BigDecimal price,
        Integer satilabilirStok,
        boolean active,
        String mainImageUrl,
        String categorySlug
) {}
