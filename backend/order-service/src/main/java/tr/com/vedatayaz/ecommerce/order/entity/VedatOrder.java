package tr.com.vedatayaz.ecommerce.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_email", nullable = false)
    private String userEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VedatOrderStatus status = VedatOrderStatus.PENDING_PAYMENT;

    @Column(name = "coupon_code")
    private String couponCode;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(name = "discount_amount", nullable = false)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "shipping_fee", nullable = false)
    @Builder.Default
    private BigDecimal shippingFee = BigDecimal.ZERO;

    private String notes;

    @Column(name = "shipping_full_name")
    private String shippingFullName;

    @Column(name = "shipping_phone")
    private String shippingPhone;

    @Column(name = "shipping_address_line")
    private String shippingAddressLine;

    @Column(name = "shipping_city")
    private String shippingCity;

    @Column(name = "shipping_district")
    private String shippingDistrict;

    @Column(name = "shipping_zip_code")
    private String shippingZipCode;

    @Column(name = "shipping_country")
    @Builder.Default
    private String shippingCountry = "Türkiye";

    @Column(name = "cancelled_reason")
    private String cancelledReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<VedatOrderItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public void durumuGuncelle(VedatOrderStatus yeniDurum, String neden) {
        if (this.status == yeniDurum) return;
        this.status = yeniDurum;
        if (yeniDurum == VedatOrderStatus.CANCELLED) {
            this.cancelledReason = neden;
        }
    }

    public void kalemEkle(VedatOrderItem kalem) {
        kalem.setOrder(this);
        this.items.add(kalem);
    }

    public boolean odemeOnayiIcinGecerli() {
        return status.odemeOnayiIcinGecerli();
    }

    public boolean iptalEdileblir() {
        return status.iptalEdileblir();
    }
}
