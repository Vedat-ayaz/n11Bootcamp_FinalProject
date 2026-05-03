package tr.com.vedatayaz.ecommerce.copilot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

/**
 * Vedat: Admin'den gelen incident analiz isteği.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VedatIncidentRequest(

        @NotNull
        VedatIncidentType incidentType,

        String orderId,
        String paymentId,
        String correlationId,
        String serviceName,

        /** 15m, 30m, 1h, 3h, 24h */
        String timeRange
) {
    public String effectiveTimeRange() {
        return (timeRange == null || timeRange.isBlank()) ? "1h" : timeRange;
    }
}
