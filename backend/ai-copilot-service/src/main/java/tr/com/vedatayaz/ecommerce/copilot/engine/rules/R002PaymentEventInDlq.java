package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-002: Payment=SUCCESS + Order=PENDING_PAYMENT + Outbox=PUBLISHED + DLQ'da event var.
 * Root cause: Event publish edilmiş ama order-service consumer işleyememiş (DLQ'a düşmüş).
 */
@Component
public class R002PaymentEventInDlq implements VedatIncidentRule {

    @Override public String ruleId() { return "R-002"; }
    @Override public int priority()  { return 2; }
    @Override public List<String> applicableIncidentTypes() { return List.of("PAYMENT_NOT_CONFIRMED"); }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.payment() == null || ctx.order() == null) return false;
        boolean paymentSuccess  = "SUCCESS".equals(ctx.payment().status());
        boolean orderPending    = "PENDING_PAYMENT".equals(ctx.order().status());
        boolean outboxPublished = hasOutboxInStatus(ctx.paymentOutbox(), "PUBLISHED");
        boolean hasDlqEvent     = hasDlqEntry(ctx.rabbitmq(), ctx.payment().iyzicoConversationId());
        return paymentSuccess && orderPending && outboxPublished && hasDlqEvent;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        DlqEntry dlq = firstDlqEntry(ctx.rabbitmq());
        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.CRITICAL,
                "PaymentCompletedEvent RabbitMQ'ya yayınlandı ancak order-service consumer mesajı işleyemedi — DLQ'da bekliyor.",
                "Order #" + ctx.order().orderId() + ": Ödeme başarılı, event publish edildi ama order-service tarafından tüketilemedi. DLQ'da kayıt var.",
                List.of("order-service", "rabbitmq"),
                List.of(
                        new Evidence("payment-service", "PAYMENT", "Payment status: SUCCESS"),
                        new Evidence("payment-service", "OUTBOX",  "Outbox event: PUBLISHED"),
                        new Evidence("rabbitmq",        "RABBITMQ","DLQ'da PaymentCompletedEvent mevcut" +
                                (dlq != null ? " — queue: " + dlq.queue() : ""))
                ),
                List.of(
                        "order-service loglarını inceleyin — consumer exception'ı tespit edin",
                        "DLQ'daki mesajı inspect edin ve payload'ı doğrulayın",
                        "order-service yeniden başlatılırsa mesaj otomatik işlenebilir",
                        "DLQ'daki mesajı orijinal queue'ya yeniden yönlendirin (re-queue)"
                ),
                List.of(
                        new SafeFix("REQUEUE_DLQ_MESSAGE", "DLQ'daki mesajı yeniden kuyruğa al", true, false)
                )
        );
    }

    private boolean hasOutboxInStatus(OutboxDiagnostic outbox, String status) {
        if (outbox == null || outbox.events() == null) return false;
        return outbox.events().stream().anyMatch(e -> status.equals(e.status()));
    }

    private boolean hasDlqEntry(RabbitMqDiagnostic mq, String conversationId) {
        if (mq == null || mq.dlqEntries() == null) return false;
        if (!mq.dlqEntries().isEmpty()) return true; // any DLQ entry is suspicious
        return false;
    }

    private DlqEntry firstDlqEntry(RabbitMqDiagnostic mq) {
        if (mq == null || mq.dlqEntries() == null || mq.dlqEntries().isEmpty()) return null;
        return mq.dlqEntries().getFirst();
    }
}
