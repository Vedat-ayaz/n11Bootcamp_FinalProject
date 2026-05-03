package tr.com.vedatayaz.ecommerce.copilot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.copilot.collector.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleEngine;
import tr.com.vedatayaz.ecommerce.copilot.entity.VedatAiIncidentAuditLog;
import tr.com.vedatayaz.ecommerce.copilot.repository.VedatAiIncidentAuditLogRepository;

import java.time.Instant;
import java.util.*;

/**
 * Vedat: Ana analiz orkestrasyon servisi.
 * Tüm collector'ları çalıştırır → context oluşturur → rule engine'e verir → audit log yazar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatIncidentAnalysisService {

    private final VedatLokiLogCollector lokiCollector;
    private final VedatJaegerTraceCollector jaegerCollector;
    private final VedatRabbitMqDiagnosticCollector rabbitMqCollector;
    private final VedatServiceHealthCollector healthCollector;
    private final VedatInternalDiagnosticClient internalClient;
    private final VedatRuleEngine ruleEngine;
    private final VedatAiIncidentAuditLogRepository auditRepo;

    public VedatIncidentAnalysisResult analyze(VedatIncidentRequest req, String adminEmail, String ipAddress) {
        long startMs = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();

        log.info("Vedat AI Copilot: analiz başlıyor [requestId={}, type={}, orderId={}, adminEmail={}]",
                requestId, req.incidentType(), req.orderId(), adminEmail);

        // ── 1. Diagnostic Data Collection ─────────────────────────────────────
        OrderDiagnostic     order     = safeGet(() -> internalClient.getOrderDiagnostic(req.orderId()));
        PaymentDiagnostic   payment   = safeGet(() -> internalClient.getPaymentDiagnostic(req.paymentId(), req.orderId()));
        InventoryDiagnostic inventory = safeGet(() -> internalClient.getInventoryDiagnostic(req.orderId()));
        OutboxDiagnostic    orderOutbox   = safeGet(() -> internalClient.getOrderOutbox(req.correlationId()));
        OutboxDiagnostic    paymentOutbox = safeGet(() -> internalClient.getPaymentOutbox(req.correlationId()));
        OutboxDiagnostic    inventoryOutbox = safeGet(() -> internalClient.getInventoryOutbox(req.correlationId()));

        List<LogEntry>      logs      = safeGet(() -> lokiCollector.collectByCorrelationId(req.correlationId(), req.effectiveTimeRange()));
        TraceDiagnostic     trace     = safeGet(() -> jaegerCollector.collect(req.correlationId(), req.effectiveTimeRange()));
        RabbitMqDiagnostic  rabbitmq  = safeGet(rabbitMqCollector::collect);
        ServiceHealthSnapshot health  = safeGet(healthCollector::collect);

        // ── 2. Build Context ──────────────────────────────────────────────────
        var ctx = new VedatIncidentContext(
                req.incidentType(), order, payment, inventory,
                logs != null ? logs : List.of(), trace,
                rabbitmq, orderOutbox, paymentOutbox, inventoryOutbox, health
        );

        // ── 3. Rule Evaluation ────────────────────────────────────────────────
        var match = ruleEngine.evaluate(ctx)
                .orElseGet(() -> ruleEngine.defaultNoMatch(ctx));

        long durationMs = System.currentTimeMillis() - startMs;

        // ── 4. Build Result ───────────────────────────────────────────────────
        var result = new VedatIncidentAnalysisResult(
                requestId,
                match.severity(),
                match.summary(),
                match.rootCause(),
                match.evidence(),
                match.affectedServices(),
                match.recommendedActions(),
                match.safeFixesAvailable(),
                List.of(match.ruleId()),
                Instant.now(),
                durationMs,
                logs != null ? logs : List.of(),
                trace,
                flattenOutboxEvents(orderOutbox, paymentOutbox, inventoryOutbox),
                rabbitmq,
                health
        );

        // ── 5. Audit Log ──────────────────────────────────────────────────────
        saveAuditLog(requestId, req, adminEmail, ipAddress, result, durationMs, match.ruleId());

        log.info("Vedat AI Copilot: analiz tamamlandı [requestId={}, severity={}, ruleId={}, durationMs={}]",
                requestId, match.severity(), match.ruleId(), durationMs);

        return result;
    }

    private List<VedatIncidentContext.OutboxEntry> flattenOutboxEvents(OutboxDiagnostic... diagnostics) {
        return Arrays.stream(diagnostics)
                .filter(Objects::nonNull)
                .filter(d -> d.events() != null)
                .flatMap(d -> d.events().stream())
                .toList();
    }

    private void saveAuditLog(String requestId, VedatIncidentRequest req, String adminEmail,
                               String ipAddress, VedatIncidentAnalysisResult result, long durationMs, String ruleId) {
        try {
            auditRepo.save(VedatAiIncidentAuditLog.builder()
                    .requestId(UUID.fromString(requestId))
                    .requestedBy(adminEmail)
                    .incidentType(req.incidentType().name())
                    .orderId(req.orderId())
                    .paymentId(req.paymentId())
                    .correlationId(req.correlationId())
                    .serviceName(req.serviceName())
                    .timeRange(req.effectiveTimeRange())
                    .severityResult(result.severity() != null ? result.severity().name() : null)
                    .rootCause(result.rootCause())
                    .durationMs((int) durationMs)
                    .matchedRules(ruleId)
                    .ipAddress(ipAddress)
                    .build());
        } catch (Exception e) {
            log.error("Vedat: Audit log kaydedilemedi: {}", e.getMessage());
        }
    }

    @FunctionalInterface
    interface DiagnosticSupplier<T> { T get() throws Exception; }

    private <T> T safeGet(DiagnosticSupplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            log.warn("Vedat: Diagnostic toplama başarısız: {}", e.getMessage());
            return null;
        }
    }
}
