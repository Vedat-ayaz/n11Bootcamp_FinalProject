package tr.com.vedatayaz.ecommerce.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * Vedat: standart hata cevap modeli. Tum servisler ayni formati doner.
 *
 * @param timestamp  hata olusma zamani (UTC)
 * @param status     HTTP status
 * @param errorCode  {@link VedatErrorCode} enum'undaki sabitlerden biri
 * @param message    insan-okur aciklama
 * @param path       request path
 * @param details    field-level validation hatalari (opsiyonel)
 * @param correlationId X-Correlation-ID header degeri (opsiyonel)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VedatErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path,
        List<FieldErrorDetail> details,
        String correlationId
) {

    public record FieldErrorDetail(String field, String message) {}

    public static VedatErrorResponse of(int status, VedatErrorCode code, String message, String path, String correlationId) {
        return new VedatErrorResponse(Instant.now(), status, code.name(), message, path, null, correlationId);
    }
}
