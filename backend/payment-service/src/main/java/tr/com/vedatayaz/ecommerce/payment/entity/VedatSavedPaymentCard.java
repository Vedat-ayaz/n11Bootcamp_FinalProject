package tr.com.vedatayaz.ecommerce.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "saved_payment_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatSavedPaymentCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 80)
    private String alias;

    @Column(name = "card_holder_name", nullable = false)
    private String cardHolderName;

    @Column(name = "encrypted_card_number", nullable = false, columnDefinition = "TEXT")
    private String encryptedCardNumber;

    @Column(name = "expire_month", nullable = false, length = 2)
    private String expireMonth;

    @Column(name = "expire_year", nullable = false, length = 2)
    private String expireYear;

    @Column(name = "card_brand", length = 40)
    private String cardBrand;

    @Column(name = "last_four", nullable = false, length = 4)
    private String lastFour;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private boolean defaultCard = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
