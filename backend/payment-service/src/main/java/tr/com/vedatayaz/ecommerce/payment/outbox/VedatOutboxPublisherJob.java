package tr.com.vedatayaz.ecommerce.payment.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

import java.time.Instant;
import java.util.List;

/**
 * Vedat: Outbox Publisher Job.
 *
 * Her 5 saniyede bir çalışır:
 *  1. PENDING / FAILED outbox kayıtlarını al (lock süresi geçmişleri).
 *  2. RabbitMQ topic exchange'ine publish et.
 *  3. Başarılıysa PUBLISHED, başarısızsa retry_count++ / DEAD.
 *
 * "At-Least-Once" garantisi: DB commit başarılıysa, event eninde sonunda iletilir.
 * İdempotency: consumer tarafında handling edilmeli.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatOutboxPublisherJob {

    private static final int BATCH_SIZE    = 50;
    private static final int LOCK_SECONDS  = 30;  // İşleme sırasında başka node almaz

    private final VedatOutboxEventRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 5_000)  // 5 saniye
    @Transactional
    public void outboxuYayinla() {
        List<VedatOutboxEvent> bekleyenler = outboxRepository.yayinlanacaklariGetir(
                Instant.now(), BATCH_SIZE);

        if (bekleyenler.isEmpty()) return;

        log.debug("Vedat: outbox publisher - {} kayıt işlenecek", bekleyenler.size());

        for (VedatOutboxEvent event : bekleyenler) {
            // Optimistic lock: başka pod almayı önle
            event.setLockedUntil(Instant.now().plusSeconds(LOCK_SECONDS));
            outboxRepository.save(event);

            try {
                rabbitTemplate.convertAndSend(
                        VedatRabbitTopology.EXCHANGE_EVENTS,
                        event.getEventType(),   // routing key = event type
                        event.getPayload()
                );
                event.publishedOlarak();
                log.debug("Vedat: outbox published - id={}, type={}", event.getId(), event.getEventType());

            } catch (AmqpException ex) {
                event.basarisizOlarak(ex.getMessage());
                log.warn("Vedat: outbox publish FAILED - id={}, retry={}/{}",
                        event.getId(), event.getRetryCount(), event.getMaxRetries(), ex);
            }

            outboxRepository.save(event);
        }
    }

    /**
     * Her gün gece 02:00'de 7 günden eski PUBLISHED kayıtları temizle.
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void eskiKayitlariTemizle() {
        Instant yediGunOnce = Instant.now().minusSeconds(7L * 24 * 3600);
        int silinen = outboxRepository.eskiYayinlananlariSil(yediGunOnce);
        if (silinen > 0) {
            log.info("Vedat: outbox temizlik - {} eski PUBLISHED kayıt silindi", silinen);
        }
    }
}
