package tr.com.vedatayaz.ecommerce.product.product.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Vedat: liste API'sinin dondurugo ozet urun DTO'su.
 * averageRating ve reviewCount gercek yorum istatistiklerini tasir.
 */
public record VedatProductResponse(
        Long id,
        String name,
        String slug,
        BigDecimal price,
        Integer satilabilirStok,
        String brand,
        String mainImageUrl,
        String categorySlug,
        boolean active,
        Long sellerId,
        Double averageRating,
        Integer reviewCount,
        java.util.List<String> availableColors,
        java.util.List<String> availableSizes
) implements Serializable {}
