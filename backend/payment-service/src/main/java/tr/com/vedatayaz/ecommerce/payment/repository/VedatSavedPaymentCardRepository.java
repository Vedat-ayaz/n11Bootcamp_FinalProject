package tr.com.vedatayaz.ecommerce.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatSavedPaymentCard;

import java.util.List;
import java.util.Optional;

public interface VedatSavedPaymentCardRepository extends JpaRepository<VedatSavedPaymentCard, Long> {

    List<VedatSavedPaymentCard> findByUserIdOrderByDefaultCardDescCreatedAtDesc(Long userId);

    Optional<VedatSavedPaymentCard> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndAliasIgnoreCase(Long userId, String alias);

    /** Vedat: BOLA kontrolü – bu kart bu kullaniciya mi ait? */
    boolean existsByIdAndUserId(Long id, Long userId);
}
