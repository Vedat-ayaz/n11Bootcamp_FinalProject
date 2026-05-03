package tr.com.vedatayaz.ecommerce.payment.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

/**
 * Vedat: Outbox'a kayıt ekleyen servis.
 * ZORUNLU: bu metodun çağıran TX ile birlikte commit edilmesi gerekir
 * → Propagation.REQUIRED (default) kullanılır.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatOutboxService {

    private final VedatOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    /**
     * Domain event'ini outbox tablosuna kaydeder.
     * Çağıran servis TX'i ile aynı commit'te gerçekleşir (at-least-once garantisi).
     *
     * @param eventType     VedatEventTypes sabiti (örn. "vedat.order.created")
     * @param aggregateType "ORDER" gibi aggregate tipi
     * @param aggregateId   aggregate'in ID'si (String)
     * @param envelope      Serialize edilecek event envelope
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void outboxaKaydet(String eventType,
                               String aggregateType,
                               String aggregateId,
                               VedatEventEnvelope<?> envelope) {
        try {
            String payloadJson = objectMapper.writeValueAsString(envelope);

            VedatOutboxEvent outboxEvent = VedatOutboxEvent.builder()
                    .eventType(eventType)
                    .eventVersion(envelope.eventVersion())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .correlationId(envelope.correlationId())
                    .payload(payloadJson)
                    .build();

            outboxRepository.save(outboxEvent);
            log.debug("Vedat: outbox kaydedildi - eventType={}, aggregateId={}", eventType, aggregateId);

        } catch (JsonProcessingException ex) {
            log.error("Vedat: outbox serialize hatası - eventType={}", eventType, ex);
            throw new VedatBusinessException(VedatErrorCode.OUTBOX_PUBLISH_FAILED,
                    "Event outbox'a yazılamadı: " + ex.getMessage());
        }
    }
}
