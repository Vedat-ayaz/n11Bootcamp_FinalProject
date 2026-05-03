package tr.com.vedatayaz.ecommerce.copilot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/**
 * Vedat: Rule engine'in ürettiği final analiz sonucu.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VedatIncidentAnalysisResult(

        String           requestId,
        VedatSeverity    severity,
        String           summary,
        String           rootCause,
        List<Evidence>   evidence,
        List<String>     affectedServices,
        List<String>     recommendedActions,
        List<SafeFix>    safeFixesAvailable,
        List<String>     matchedRules,
        Instant          analyzedAt,
        long             analysisTimeMs,

        /* Related raw data */
        List<VedatIncidentContext.LogEntry>  relatedLogs,
        VedatIncidentContext.TraceDiagnostic traceInfo,
        List<VedatIncidentContext.OutboxEntry> outboxEvents,
        VedatIncidentContext.RabbitMqDiagnostic rabbitmqInfo,
        VedatIncidentContext.ServiceHealthSnapshot healthSnapshot

) {
    public record Evidence(
            String source,
            String type,      // LOG | METRIC | OUTBOX | TRACE | RABBITMQ | ORDER | PAYMENT | INVENTORY
            String message
    ) {}

    public record SafeFix(
            String  name,
            String  description,
            boolean requiresAdminApproval,
            boolean available          // false = "Coming Soon"
    ) {}

    public enum VedatSeverity { CRITICAL, HIGH, MEDIUM, LOW, INFO }
}
