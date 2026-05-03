package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Idempotency key tablosundaki istek durumu.
 * Duplicate istekleri tespit etmek icin kullanilir.
 *
 * PROCESSING → COMPLETED
 *           ↘ FAILED
 */
public enum IdempotencyStatus {

    /** Istek alindi, isleniyor. */
    PROCESSING,

    /** Istek basariyla tamamlandi, response cache'lendi. */
    COMPLETED,

    /** Istek basarisiz oldu, ayni key ile retry yapilabilir. */
    FAILED
}
