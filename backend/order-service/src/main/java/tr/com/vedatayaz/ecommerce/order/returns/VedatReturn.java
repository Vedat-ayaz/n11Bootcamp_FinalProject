package tr.com.vedatayaz.ecommerce.order.returns;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import tr.com.vedatayaz.ecommerce.common.enums.ReturnStatus;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderItem;

import java.time.Instant;

/**
 * Vedat: Ürün iade (geri gönderim) talebi entity.
 * Müşteri, ürünü fiziksel olarak geri göndermek için talep açar.
 * Return onaylandıktan sonra kargo kodu ve talimatlar gönderilir.
 */
@Entity
@Table(name = "returns", indexes = {
        @Index(name = "idx_returns_order_id", columnList = "order_id"),
        @Index(name = "idx_returns_user_id",  columnList = "user_id"),
        @Index(name = "idx_returns_status",   columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private VedatOrder order;

    @Column(name = "order_number", nullable = false, length = 30)
    private String orderNumber;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", nullable = false)
    private VedatOrderItem orderItem;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name", nullable = false, length = 256)
    private String productName;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    @Builder.Default
    private ReturnStatus status = ReturnStatus.REQUESTED;

    @Column(name = "reason", nullable = false, length = 64)
    private String reason;

    @Column(name = "description", length = 512)
    private String description;

    /** Admin onayladığında kargo firması tarafından verilen iade kodu. */
    @Column(name = "return_cargo_code", length = 64)
    private String returnCargoCode;

    /** Müşteriye gönderilen kargo talimatları. */
    @Column(name = "return_instructions", length = 256)
    private String returnInstructions;

    @Column(name = "rejection_reason", length = 256)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "received_at")
    private Instant receivedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public boolean onaylanabilirMi() {
        return status == ReturnStatus.REQUESTED;
    }

    public boolean urunTeslimAlindi() {
        return status == ReturnStatus.APPROVED;
    }
}
