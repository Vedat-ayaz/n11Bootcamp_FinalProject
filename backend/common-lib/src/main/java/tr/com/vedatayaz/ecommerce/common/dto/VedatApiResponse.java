package tr.com.vedatayaz.ecommerce.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

import java.time.Instant;

/**
 * Vedat: basit envelope. Basari durumunda data, hata durumunda message kullanilir.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VedatApiResponse<T>(
        boolean success,
        T data,
        String message,
        Instant timestamp
) {
    public static <T> VedatApiResponse<T> ok(T data) {
        return new VedatApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> VedatApiResponse<T> ok(T data, String message) {
        return new VedatApiResponse<>(true, data, message, Instant.now());
    }

    public static <T> VedatApiResponse<T> fail(String message) {
        return new VedatApiResponse<>(false, null, message, Instant.now());
    }

    /** Vedat: Türkçe takma isimler — tüm projeyle tutarlı. */
    public static <T> VedatApiResponse<T> basarili(T data) {
        return ok(data);
    }

    public static <T> VedatApiResponse<T> basarili(T data, String message) {
        return ok(data, message);
    }

    public static <T> VedatApiResponse<T> hata(String message) {
        return fail(message);
    }

    public static <T> VedatApiResponse<T> hata(VedatErrorCode errorCode, String message) {
        return new VedatApiResponse<>(false, null,
                "[" + errorCode.name() + "] " + message, Instant.now());
    }
}
