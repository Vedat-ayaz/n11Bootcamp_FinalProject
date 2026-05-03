package tr.com.vedatayaz.ecommerce.copilot.engine;

import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.VedatSeverity;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;

import java.util.List;

/**
 * Vedat: Her kural bu interface'i implement eder.
 * Rule Engine sırayla çalıştırır, ilk match'i döner (priority ASC).
 */
public interface VedatIncidentRule {

    /** Kuralın benzersiz ID'si — audit log'a yazılır. */
    String ruleId();

    /** Hangi incident türleri için geçerli. Boş ise hepsi. */
    List<String> applicableIncidentTypes();

    /** Bu kural için koşul değerlendirmesi. */
    boolean matches(VedatIncidentContext ctx);

    /** Kural eşleştiğinde döndürülecek analiz parçası. */
    VedatRuleMatch apply(VedatIncidentContext ctx);

    /** Küçük sayı = önce çalış. */
    int priority();
}
