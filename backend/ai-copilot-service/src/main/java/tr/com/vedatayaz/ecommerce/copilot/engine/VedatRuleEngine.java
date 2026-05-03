package tr.com.vedatayaz.ecommerce.copilot.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.Evidence;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.SafeFix;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.VedatSeverity;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Vedat: Rule-based incident analiz motoru.
 * Tüm kuralları priority sırasıyla değerlendirir, ilk eşleşeni döner.
 * Eğer hiçbir kural eşleşmezse genel bir "NO_MATCH" sonucu üretir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatRuleEngine {

    private final List<VedatIncidentRule> rules;

    public Optional<VedatRuleMatch> evaluate(VedatIncidentContext ctx) {
        return rules.stream()
                .sorted(Comparator.comparingInt(VedatIncidentRule::priority))
                .filter(r -> isApplicable(r, ctx))
                .filter(r -> {
                    try {
                        return r.matches(ctx);
                    } catch (Exception e) {
                        log.warn("Vedat: Rule {} evaluate hatası: {}", r.ruleId(), e.getMessage());
                        return false;
                    }
                })
                .map(r -> r.apply(ctx))
                .findFirst();
    }

    public List<VedatRuleMatch> evaluateAll(VedatIncidentContext ctx) {
        return rules.stream()
                .sorted(Comparator.comparingInt(VedatIncidentRule::priority))
                .filter(r -> isApplicable(r, ctx))
                .filter(r -> {
                    try { return r.matches(ctx); }
                    catch (Exception e) { return false; }
                })
                .map(r -> r.apply(ctx))
                .toList();
    }

    private boolean isApplicable(VedatIncidentRule rule, VedatIncidentContext ctx) {
        List<String> applicable = rule.applicableIncidentTypes();
        if (applicable == null || applicable.isEmpty()) return true;
        return applicable.contains(ctx.incidentType().name());
    }

    /** Hiçbir kural eşleşmediğinde dönen default sonuç. */
    public VedatRuleMatch defaultNoMatch(VedatIncidentContext ctx) {
        return new VedatRuleMatch(
                "R-000",
                VedatSeverity.INFO,
                "Belirtilen parametreler için bilinen bir root cause tespit edilemedi.",
                "Otomatik analiz yeterli veri bulamadı. Manuel inceleme önerilir.",
                List.of(),
                List.of(new Evidence("ai-copilot-service", "ANALYSIS",
                        "Incident type: " + ctx.incidentType())),
                List.of(
                        "Loglarda manuel olarak correlation ID ile arama yapın",
                        "Jaeger UI'da trace geçmişini kontrol edin",
                        "İlgili servis loglarını inceleyin"
                ),
                List.of()
        );
    }
}
