package tr.com.vedatayaz.ecommerce.product.product;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;
import tr.com.vedatayaz.ecommerce.product.category.VedatCategory;
import tr.com.vedatayaz.ecommerce.product.common.VedatAuditableEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Vedat: ana urun entity'si. Soft delete @SQLRestriction ile -
 * is_deleted = false olanlar otomatik filtreleniyor.
 */
@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_slug", columnList = "slug", unique = true),
        @Index(name = "idx_products_category", columnList = "category_id"),
        @Index(name = "idx_products_brand", columnList = "brand")
})
@SQLRestriction("is_deleted = false")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatProduct extends VedatAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 220)
    private String slug;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Column(name = "reserved_stock", nullable = false)
    private Integer reservedStock;

    @Column(name = "brand", length = 80)
    private String brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private VedatCategory category;

    @Column(name = "available_colors")
    private String availableColors;

    @Column(name = "available_sizes")
    private String availableSizes;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    /** Vedat: Satıcı marketplace — NULL ise platform ürünü. */
    @Column(name = "seller_id")
    private Long sellerId;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<VedatProductImage> images = new ArrayList<>();

    /**
     * Vedat: gercek satilabilir stok (overselling engeli).
     */
    public int satilabilirStok() {
        int stock = stockQuantity != null ? stockQuantity : 0;
        int reserved = reservedStock != null ? reservedStock : 0;
        return Math.max(0, stock - reserved);
    }

    public boolean stokYeterliMi(int istenenMiktar) {
        return satilabilirStok() >= istenenMiktar;
    }
}
