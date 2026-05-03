package tr.com.vedatayaz.ecommerce.copilot.engine;

import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.Evidence;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.SafeFix;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.VedatSeverity;

import java.util.List;

/**
 * Vedat: Bir kural eşleşmesinin sonucu.
 */
public record VedatRuleMatch(
        String        ruleId,
        VedatSeverity severity,
        String        rootCause,
        String        summary,
        List<String>  affectedServices,
        List<Evidence> evidence,
        List<String>  recommendedActions,
        List<SafeFix> safeFixesAvailable
) {}
