package tr.com.vedatayaz.ecommerce.inventory.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VedatOutboxPublisherJob {

    private final VedatOutboxEventRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    /**
     * Her 5 saniyede bir PENDING veya FAILED outbox kayıtlarını RabbitMQ'ya basar.
     */
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishEvents() {
        // Aynı anda birden fazla instance'ın aynı kayıtları basmaması için pessimistic lock + 10 kayıt limiti.
        List<VedatOutboxEvent> events = outboxRepository.lockBekleyenleriGetir(
                Instant.now(), PageRequest.of(0, 10));

        if (events.isEmpty()) return;

        log.debug("Vedat: outbox publisher {} adet event buldu", events.size());

        for (VedatOutboxEvent event : events) {
            try {
                // Mesajı RabbitMQ'ya gönder (Routing key event_type'dan gelir veya custom map yapılabilir)
                rabbitTemplate.convertAndSend(
                        VedatRabbitTopology.EXCHANGE_EVENTS,
                        event.getEventType(),
                        event.getPayload(),
                        message -> {
                            message.getMessageProperties().setCorrelationId(event.getCorrelationId());
                            return message;
                        }
                );

                event.publishedOlarak();
                outboxRepository.save(event);
                log.info("Vedat: event RabbitMQ'ya iletildi - type={}, id={}", event.getEventType(), event.getAggregateId());

            } catch (Exception e) {
                log.error("Vedat: event gönderimi sırasında hata! eventId={}", event.getId(), e);
                event.basarisizOlarak(e.getMessage());
                outboxRepository.save(event);
            }
        }
    }
}
