package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Outbox Pattern - her servisin outbox_events tablosundaki kayit durumu.
 * PENDING → PROCESSING → PUBLISHED
 *                     ↘ FAILED → DEAD (max retry asildi)
 */
public enum OutboxStatus {

    /** Henuz publish edilmedi, scheduler bekliyor. */
    PENDING,

    /** Scheduler tarafindan alindi, publish ediliyor. */
    PROCESSING,

    /** RabbitMQ'ya basariyla iletildi. */
    PUBLISHED,

    /** Publish denemesi basarisiz oldu, yeniden denenecek. */
    FAILED,

    /** Max retry sayisi asildi, manuel mudahale gerekiyor. */
    DEAD
}
