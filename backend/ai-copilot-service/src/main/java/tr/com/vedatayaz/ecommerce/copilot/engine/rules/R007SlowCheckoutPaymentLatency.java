package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-007: Trace total duration > threshold + slowest span = payment-service
 * Root cause: Checkout yavaşlığı iyzico provider latency'den kaynaklanıyor.
 */
@Component
public class R007SlowCheckoutPaymentLatency implements VedatIncidentRule {

    @Value("${vedat.analysis.slow-checkout-threshold-ms:10000}")
    private long thresholdMs;

    @Override public String ruleId() { return "R-007"; }
    @Override public int priority()  { return 7; }
    @Override public List<String> applicableIncidentTypes() { return List.of("SLOW_CHECKOUT"); }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.trace() == null) return false;
        boolean slow = ctx.trace().totalDurationMs() > thresholdMs;
        boolean paymentIsSlowest = "payment-service".equalsIgnoreCase(ctx.trace().slowestService());
        return slow && paymentIsSlowest;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        var trace = ctx.trace();
        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.MEDIUM,
                "Checkout akışı yavaş — en yüksek latency payment-service'te tespit edildi. Muhtemel neden: iyzico API yanıt gecikmesi.",
                String.format("Toplam checkout süresi: %dms (eşik: %dms). En yavaş servis: %s (%dms)",
                        trace.totalDurationMs(), thresholdMs, trace.slowestService(), trace.slowestSpanMs()),
                List.of("payment-service", "api-gateway"),
                List.of(
                        new Evidence("jaeger", "TRACE",   "Total duration: " + trace.totalDurationMs() + "ms"),
                        new Evidence("payment-service", "TRACE", "Slowest span: " + trace.slowestSpanMs() + "ms"),
                        new Evidence("payment-service", "LOG",   "iyzico API çağrı süresi yüksek")
                ),
                List.of(
                        "iyzico API status sayfasını kontrol edin (status.iyzico.com)",
                        "payment-service'te iyzico timeout konfigürasyonunu gözden geçirin",
                        "Yoğun trafik saatlerinde asenkron ödeme akışına geçmeyi değerlendirin",
                        "payment-service için Resilience4j timeout ayarlarını optimize edin",
                        "Circuit breaker threshold'unu düşürün"
                ),
                List.of()
        );
    }
}
