package tr.com.vedatayaz.ecommerce.cart.coupon;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.cart.common.VedatAuditableEntity;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatCoupon extends VedatAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private VedatDiscountType discountType;

    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "min_order_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minOrderAmount;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Vedat: kupon kullanim kosullari uzerinde domain logic.
     * Tek noktada toplaniyor (clean code: tell-don't-ask).
     */
    public boolean kullanilabilirMi(BigDecimal orderSubtotal) {
        if (!active) return false;
        if (expiresAt.isBefore(Instant.now())) return false;
        if (usageLimit != null && usedCount >= usageLimit) return false;
        return orderSubtotal.compareTo(minOrderAmount) >= 0;
    }

    public void kullanimSayisiniArtir() {
        this.usedCount = (this.usedCount == null ? 0 : this.usedCount) + 1;
    }
}
