package tr.com.vedatayaz.ecommerce.payment.reconciliation;

import com.iyzipay.Options;
import com.iyzipay.model.Locale;
import com.iyzipay.model.Payment;
import com.iyzipay.request.RetrievePaymentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentCompletedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentFailedPayload;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPayment;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPaymentStatus;
import tr.com.vedatayaz.ecommerce.payment.feign.VedatOrderFeignClient;
import tr.com.vedatayaz.ecommerce.payment.outbox.VedatOutboxService;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatPaymentRepository;

import java.time.Instant;
import java.util.List;

/**
 * Vedat: Payment Reconciliation Job.
 *
 * Her 5 dakikada bir çalışır. WAITING_3DS durumunda takılı kalan
 * ödemeleri Iyzico API'sinden sorgular ve durumu günceller.
 *
 * Exponential Backoff:
 *   1. deneme → +5dk
 *   2. deneme → +15dk
 *   3. deneme → +30dk
 *   ...
 *   10. deneme → MANUAL_REVIEW
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatPaymentReconciliationJob {

    private static final int  MAX_ATTEMPTS       = 10;
    private static final long BASE_DELAY_MINUTES = 5L;

    private final VedatPaymentRepository paymentRepository;
    private final VedatOrderFeignClient   orderFeignClient;
    private final VedatOutboxService      outboxService;
    private final Options                 iyzicoOptions;

    @Scheduled(cron = "${vedat.payment.reconciliation.cron:0 */5 * * * *}")
    @Transactional
    public void reconcileEt() {
        List<VedatPayment> bekleyenler = paymentRepository.reconciliationBekleyenleriGetir(
                Instant.now(), MAX_ATTEMPTS);

        if (bekleyenler.isEmpty()) return;

        log.info("Vedat: reconciliation başladı - {} ödeme kontrol edilecek", bekleyenler.size());

        for (VedatPayment payment : bekleyenler) {
            try {
                iyzicoKontrolEt(payment);
            } catch (Exception ex) {
                log.error("Vedat: reconciliation hatası - paymentId={}", payment.getId(), ex);
                hataKaydet(payment, ex.getMessage());
            }
            paymentRepository.save(payment);
        }
    }

    private void iyzicoKontrolEt(VedatPayment payment) {
        if (payment.getIyzicoPaymentId() == null && payment.getIyzicoToken() == null) {
            log.warn("Vedat: reconciliation - iyzicoToken/PaymentId yok, paymentId={}", payment.getId());
            hataKaydet(payment, "Iyzico token/paymentId eksik");
            return;
        }

        var request = new RetrievePaymentRequest();
        request.setLocale(Locale.TR.getValue());
        request.setConversationId(payment.getIyzicoConversationId());
        request.setPaymentId(payment.getIyzicoPaymentId() != null
                ? payment.getIyzicoPaymentId()
                : payment.getIyzicoToken());

        Payment iyzicoPayment = Payment.retrieve(request, iyzicoOptions);

        payment.setReconciliationAttemptCount(
                (short)(payment.getReconciliationAttemptCount() + 1));

        if ("success".equalsIgnoreCase(iyzicoPayment.getStatus())) {
            // Ödeme başarılı — güncelle
            payment.setIyzicoPaymentId(iyzicoPayment.getPaymentId());
            payment.setStatus(VedatPaymentStatus.SUCCESS);
            payment.setLastReconciliationError(null);

            orderFeignClient.odemeOnaylandi(payment.getOrderNumber());

            var payload = new PaymentCompletedPayload(payment.getId(), null,
                    payment.getUserId(), null, payment.getAmount(), "IYZICO");
            outboxService.outboxaKaydet(VedatEventTypes.PAYMENT_COMPLETED, "PAYMENT",
                    String.valueOf(payment.getId()),
                    VedatEventEnvelope.of(VedatEventTypes.PAYMENT_COMPLETED,
                            MDC.get("correlationId"), payload));

            log.info("Vedat: reconciliation BAŞARILI - paymentId={}, orderNumber={}",
                    payment.getId(), payment.getOrderNumber());

        } else if ("failure".equalsIgnoreCase(iyzicoPayment.getStatus())) {
            // Ödeme başarısız — güncelle
            String neden = iyzicoPayment.getErrorMessage();
            payment.setStatus(VedatPaymentStatus.FAILED);
            payment.setFailureReason(neden);
            payment.setIyzicoErrorCode(iyzicoPayment.getErrorCode());
            payment.setIyzicoErrorMessage(neden);

            orderFeignClient.odemeBasarisiz(payment.getOrderNumber(),
                    neden != null ? neden : "Iyzico reconciliation: başarısız");

            var payload = new PaymentFailedPayload(null, payment.getUserId(), null, neden);
            outboxService.outboxaKaydet(VedatEventTypes.PAYMENT_FAILED, "PAYMENT",
                    String.valueOf(payment.getId()),
                    VedatEventEnvelope.of(VedatEventTypes.PAYMENT_FAILED,
                            MDC.get("correlationId"), payload));

            log.info("Vedat: reconciliation BAŞARISIZ - paymentId={}, neden={}",
                    payment.getId(), neden);

        } else {
            // Hâlâ bekleniyor — backoff ile yeniden dene
            long delayCap = Math.min(payment.getReconciliationAttemptCount() * BASE_DELAY_MINUTES, 60L);
            payment.setNextReconciliationAt(Instant.now().plusSeconds(delayCap * 60));
            log.debug("Vedat: reconciliation BEKLENIYOR - paymentId={}, sonraki=+{}dk",
                    payment.getId(), delayCap);
        }
    }

    private void hataKaydet(VedatPayment payment, String hata) {
        payment.setReconciliationAttemptCount(
                (short)(payment.getReconciliationAttemptCount() + 1));
        payment.setLastReconciliationError(
                hata != null && hata.length() > 512 ? hata.substring(0, 512) : hata);

        if (payment.getReconciliationAttemptCount() >= MAX_ATTEMPTS) {
            payment.setStatus(VedatPaymentStatus.MANUAL_REVIEW);
            log.error("Vedat: reconciliation MAX_ATTEMPTS aşıldı → MANUAL_REVIEW - paymentId={}",
                    payment.getId());
        } else {
            long delay = Math.min(payment.getReconciliationAttemptCount() * BASE_DELAY_MINUTES, 60L);
            payment.setNextReconciliationAt(Instant.now().plusSeconds(delay * 60));
        }
    }
}
