package tr.com.vedatayaz.ecommerce.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPayment;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPaymentStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VedatPaymentRepository extends JpaRepository<VedatPayment, Long> {

    Optional<VedatPayment> findByOrderNumber(String orderNumber);

    Optional<VedatPayment> findByCallbackToken(String callbackToken);

    Optional<VedatPayment> findByIyzicoToken(String token);

    List<VedatPayment> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<VedatPayment> findByStatus(VedatPaymentStatus status);

    /**
     * Vedat: Reconciliation job için — WAITING_3DS ve zamanı gelmiş ödemeler.
     * next_reconciliation_at null (hiç denenmemiş) veya geçmiş olanlar.
     */
    @Query("""
           SELECT p FROM VedatPayment p
           WHERE p.status = 'WAITING_3DS'
             AND (p.nextReconciliationAt IS NULL OR p.nextReconciliationAt <= :now)
             AND p.reconciliationAttemptCount < :maxAttempts
           ORDER BY p.createdAt ASC
           """)
    List<VedatPayment> reconciliationBekleyenleriGetir(
            @Param("now") Instant now,
            @Param("maxAttempts") int maxAttempts);

    /** Vedat: BOLA kontrolü – bu odeme bu kullaniciya mi ait? */
    boolean existsByIdAndUserId(Long id, Long userId);
}
