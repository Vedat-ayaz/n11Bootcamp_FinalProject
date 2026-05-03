package tr.com.vedatayaz.ecommerce.inventory.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatOutboxService {

    private final VedatOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    /**
     * Event'i outbox tablosuna kaydeder. Sipariş/Stok işlemi ile aynı transaction'da olmalıdır.
     */
    @Transactional
    public void kaydet(String eventType, String aggregateType, String aggregateId, String correlationId, Object payload) {
        try {
            VedatEventEnvelope<Object> envelope = VedatEventEnvelope.of(eventType, correlationId, payload);
            String jsonPayload = objectMapper.writeValueAsString(envelope);

            VedatOutboxEvent event = VedatOutboxEvent.builder()
                    .eventId(envelope.eventId())
                    .eventType(eventType)
                    .eventVersion(envelope.eventVersion())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .correlationId(correlationId)
                    .payload(jsonPayload)
                    .createdAt(Instant.now())
                    .build();

            outboxRepository.save(event);
            log.debug("Vedat: outbox kaydi yapildi - type={}, id={}", eventType, aggregateId);

        } catch (Exception e) {
            log.error("Vedat: outbox kaydi sirasinda hata!", e);
            throw new RuntimeException("Outbox kaydi basarisiz", e);
        }
    }
}
