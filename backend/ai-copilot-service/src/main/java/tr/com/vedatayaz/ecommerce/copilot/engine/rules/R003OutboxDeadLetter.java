package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-003: Payment=SUCCESS + Order=PENDING_PAYMENT + Outbox=DEAD
 * Root cause: Max retry aşıldı, event dead lettered — manuel müdahale gerekiyor.
 */
@Component
public class R003OutboxDeadLetter implements VedatIncidentRule {

    @Override public String ruleId() { return "R-003"; }
    @Override public int priority()  { return 3; }
    @Override public List<String> applicableIncidentTypes() { return List.of("PAYMENT_NOT_CONFIRMED"); }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.payment() == null || ctx.order() == null) return false;
        return "SUCCESS".equals(ctx.payment().status())
                && "PENDING_PAYMENT".equals(ctx.order().status())
                && hasOutboxInStatus(ctx.paymentOutbox(), "DEAD");
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        var dead = ctx.paymentOutbox().events().stream()
                .filter(e -> "DEAD".equals(e.status())).findFirst().orElse(null);
        String errMsg = dead != null ? dead.errorMessage() : "Bilinmiyor";

        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.CRITICAL,
                "PaymentCompletedEvent max retry sayısını aştı ve DEAD durumuna geçti — otomatik kurtarma mümkün değil, manuel müdahale gerekiyor.",
                "Order #" + ctx.order().orderId() + ": Outbox event max retry (" +
                        (dead != null ? dead.maxRetries() : "?") + ") aştı. Son hata: " + errMsg,
                List.of("payment-service", "rabbitmq", "order-service"),
                List.of(
                        new Evidence("payment-service", "PAYMENT", "Payment status: SUCCESS"),
                        new Evidence("payment-service", "OUTBOX",  "Outbox event: DEAD, maxRetries aşıldı"),
                        new Evidence("payment-service", "LOG",     "Son hata: " + errMsg)
                ),
                List.of(
                        "DEAD outbox event'i inceleyin ve hata nedenini tespit edin",
                        "RabbitMQ bağlantısını ve exchange konfigürasyonunu kontrol edin",
                        "Event payload'ını manuel olarak doğrulayın",
                        "Gerekirse siparişi manuel olarak CONFIRMED durumuna güncelleyin",
                        "DEAD event'i silerek yeniden oluşturun"
                ),
                List.of(
                        new SafeFix("RECREATE_OUTBOX_EVENT", "DEAD event'i yeniden oluştur", true, false),
                        new SafeFix("MANUAL_ORDER_CONFIRM",  "Siparişi manuel onayla",        true, false)
                )
        );
    }

    private boolean hasOutboxInStatus(VedatIncidentContext.OutboxDiagnostic outbox, String status) {
        if (outbox == null || outbox.events() == null) return false;
        return outbox.events().stream().anyMatch(e -> status.equals(e.status()));
    }
}
