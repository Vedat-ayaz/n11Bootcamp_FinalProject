package tr.com.vedatayaz.ecommerce.order.coupon;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: İndirim kuponu tanımı.
 */
@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 16)
    @Builder.Default
    private DiscountType discountType = DiscountType.PERCENTAGE;

    @Column(name = "discount_value", nullable = false)
    private BigDecimal discountValue;

    @Column(name = "min_order_amount")
    @Builder.Default
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    /** NULL = sınırsız kullanım */
    @Column(name = "max_uses")
    private Integer maxUses;

    /** Kullanıcı başına maksimum kullanım (varsayılan: 1) */
    @Column(name = "max_uses_per_user")
    @Builder.Default
    private Integer maxUsesPerUser = 1;

    @Column(name = "first_order_only", nullable = false)
    @Builder.Default
    private boolean firstOrderOnly = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "valid_from", nullable = false)
    @Builder.Default
    private Instant validFrom = Instant.now();

    @Column(name = "valid_until")
    private Instant validUntil;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ── Domain metotları ──────────────────────────────────────────────

    public boolean gecerliMi() {
        Instant now = Instant.now();
        if (!active) return false;
        if (now.isBefore(validFrom)) return false;
        return validUntil == null || now.isBefore(validUntil);
    }

    /**
     * İndirim tutarını hesapla.
     * @param orderAmount Sipariş tutarı
     * @return İndirim miktarı
     */
    public BigDecimal indirimHesapla(BigDecimal orderAmount) {
        if (discountType == DiscountType.PERCENTAGE) {
            return orderAmount.multiply(discountValue)
                    .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        }
        // FIXED: indirim tutarı sipariş tutarından büyük olamaz
        return discountValue.min(orderAmount);
    }

    public enum DiscountType {
        PERCENTAGE,
        FIXED
    }
}
