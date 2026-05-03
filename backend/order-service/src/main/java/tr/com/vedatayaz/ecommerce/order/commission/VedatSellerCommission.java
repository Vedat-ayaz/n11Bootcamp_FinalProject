package tr.com.vedatayaz.ecommerce.order.commission;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Sipariş kalemi başına satıcı komisyon kaydı.
 */
@Entity
@Table(name = "seller_commissions", indexes = {
        @Index(name = "idx_commissions_seller", columnList = "seller_id"),
        @Index(name = "idx_commissions_order",  columnList = "order_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatSellerCommission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "item_total", nullable = false)
    private BigDecimal itemTotal;

    @Column(name = "commission_rate", nullable = false)
    private BigDecimal commissionRate;

    @Column(name = "commission_amount", nullable = false)
    private BigDecimal commissionAmount;

    @Column(name = "seller_earning", nullable = false)
    private BigDecimal sellerEarning;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Builder.Default
    private CommissionStatus status = CommissionStatus.PENDING;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ── Factory metot ─────────────────────────────────────────────────

    /**
     * Vedat: Sipariş kalemi için komisyon hesapla.
     *
     * @param orderId       Sipariş ID
     * @param orderItemId   Sipariş kalemi ID
     * @param sellerId      Satıcı kullanıcı ID
     * @param productId     Ürün ID
     * @param itemTotal     Kalem toplam tutarı
     * @param commissionRate Komisyon oranı (%)
     */
    public static VedatSellerCommission hesapla(Long orderId, Long orderItemId,
                                                Long sellerId, Long productId,
                                                BigDecimal itemTotal,
                                                BigDecimal commissionRate) {
        BigDecimal commissionAmount = itemTotal
                .multiply(commissionRate)
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);

        BigDecimal sellerEarning = itemTotal.subtract(commissionAmount);

        return VedatSellerCommission.builder()
                .orderId(orderId)
                .orderItemId(orderItemId)
                .sellerId(sellerId)
                .productId(productId)
                .itemTotal(itemTotal)
                .commissionRate(commissionRate)
                .commissionAmount(commissionAmount)
                .sellerEarning(sellerEarning)
                .build();
    }

    /** Ödeme onaylandığında durumu güncelle. */
    public void onayla() {
        this.status = CommissionStatus.CONFIRMED;
    }

    /** İade/iptal durumunda komisyonu iptal et. */
    public void iptalEt() {
        this.status = CommissionStatus.CANCELLED;
    }

    /** Komisyon ödendiğinde kaydet. */
    public void odendi() {
        this.status = CommissionStatus.PAID;
        this.paidAt = Instant.now();
    }
}
