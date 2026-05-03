package tr.com.vedatayaz.ecommerce.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Vedat: tum domain event'lerinin payload sarmalayicisi.
 * RabbitMQ'da bu envelope JSON olarak gonderilir; consumer eventType'a gore
 * payload'i kendi DTO'suna deserialize eder.
 */
public record VedatEventEnvelope<T>(
        UUID eventId,
        String eventType,
        String eventVersion,
        Instant occurredAt,
        String correlationId,
        T payload
) {
    /** Vedat: Varsayilan olarak v1, ilerleyen versiyonlarda v2 gecisi icin alan mevcut. */
    public static <T> VedatEventEnvelope<T> of(String eventType, String correlationId, T payload) {
        return new VedatEventEnvelope<>(UUID.randomUUID(), eventType, "v1", Instant.now(), correlationId, payload);
    }

    public static <T> VedatEventEnvelope<T> of(String eventType, String version, String correlationId, T payload) {
        return new VedatEventEnvelope<>(UUID.randomUUID(), eventType, version, Instant.now(), correlationId, payload);
    }
}
