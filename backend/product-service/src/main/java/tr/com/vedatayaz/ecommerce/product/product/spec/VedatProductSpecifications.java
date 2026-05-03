package tr.com.vedatayaz.ecommerce.product.product.spec;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import tr.com.vedatayaz.ecommerce.product.product.VedatProduct;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Vedat: dinamik urun filtreleme. Specification API kullaniliyor cunku
 * filtre sayisi dusukten yuksege degisken (Open/Closed Principle - yeni
 * filtre eklenecekse buraya statik metod eklenir, baska kod degismez).
 */
public final class VedatProductSpecifications {

    private VedatProductSpecifications() {}

    public static Specification<VedatProduct> filtreyle(VedatProductFilter filtre) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // sadece silinmemis ve aktif urunler (public listede)
            predicates.add(cb.isFalse(root.get("deleted")));
            if (filtre.aktifMi() != null) {
                predicates.add(cb.equal(root.get("active"), filtre.aktifMi()));
            }

            if (filtre.kategoriSlug() != null && !filtre.kategoriSlug().isBlank()) {
                predicates.add(cb.equal(root.get("category").get("slug"), filtre.kategoriSlug()));
            }

            if (filtre.kategoriId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), filtre.kategoriId()));
            }

            if (filtre.brand() != null && !filtre.brand().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), filtre.brand().toLowerCase()));
            }

            if (filtre.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filtre.minPrice()));
            }

            if (filtre.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filtre.maxPrice()));
            }

            if (Boolean.TRUE.equals(filtre.inStock())) {
                // satilabilir stok > 0
                predicates.add(cb.greaterThan(
                        cb.diff(root.<Integer>get("stockQuantity"), root.<Integer>get("reservedStock")), 0));
            }

            if (filtre.aramaMetni() != null && !filtre.aramaMetni().isBlank()) {
                String pattern = "%" + filtre.aramaMetni().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern)
                ));
            }

            if (filtre.sellerId() != null) {
                predicates.add(cb.equal(root.get("sellerId"), filtre.sellerId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public record VedatProductFilter(
            Long kategoriId,
            String kategoriSlug,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String aramaMetni,
            Boolean aktifMi,
            Long sellerId
    ) {}
}
