package tr.com.vedatayaz.ecommerce.order.coupon;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Kupon kullanım kaydı — abuse detection için.
 */
@Entity
@Table(name = "coupon_usages", indexes = {
        @Index(name = "idx_coupon_usages_user_coupon", columnList = "user_id, coupon_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatCouponUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    private VedatCoupon coupon;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "discount_amount", nullable = false)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "used_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant usedAt = Instant.now();
}
