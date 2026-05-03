package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-001: Payment=SUCCESS + Order=PENDING_PAYMENT + Outbox=PENDING
 * Root cause: PaymentCompletedEvent outbox tablosunda publish bekliyor.
 */
@Component
public class R001PaymentSuccessOutboxPending implements VedatIncidentRule {

    @Override public String ruleId() { return "R-001"; }
    @Override public int priority()  { return 1; }

    @Override
    public List<String> applicableIncidentTypes() {
        return List.of("PAYMENT_NOT_CONFIRMED");
    }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.payment() == null || ctx.order() == null) return false;
        boolean paymentSuccess  = "SUCCESS".equals(ctx.payment().status());
        boolean orderPending    = "PENDING_PAYMENT".equals(ctx.order().status());
        boolean outboxPending   = hasOutboxInStatus(ctx.paymentOutbox(), "PENDING");
        return paymentSuccess && orderPending && outboxPending;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        String orderId   = ctx.order().orderId();
        String paymentId = ctx.payment().paymentId();
        OutboxEntry outboxEvent = firstOutboxEvent(ctx.paymentOutbox());

        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.CRITICAL,
                "Ödeme başarılı ancak PaymentCompletedEvent outbox tablosunda PENDING durumda — henüz publish edilmedi.",
                "Order #" + orderId + " için ödeme tamamlandı (ID: " + paymentId + ") ancak sipariş hâlâ PENDING_PAYMENT durumunda. PaymentCompletedEvent outbox tablosunda birikmekte.",
                List.of("payment-service", "order-service", "rabbitmq"),
                List.of(
                        new Evidence("payment-service", "PAYMENT", "Payment status: SUCCESS, ID: " + paymentId),
                        new Evidence("order-service",   "ORDER",   "Order status: PENDING_PAYMENT, ID: " + orderId),
                        new Evidence("payment-service", "OUTBOX",  "Outbox event PENDING" + (outboxEvent != null ? ", retryCount: " + outboxEvent.retryCount() : ""))
                ),
                List.of(
                        "RabbitMQ broker bağlantısını kontrol edin (vedat-rabbitmq:5672)",
                        "payment-service outbox publisher job'ının çalıştığını doğrulayın",
                        "OutboxEvent tablosunda bu orderId için PENDING kayıt sayısını kontrol edin",
                        "Gerekirse outbox event'i manuel olarak yeniden tetikleyin"
                ),
                List.of(
                        new SafeFix("RETRY_OUTBOX_EVENT", "Outbox event'i yeniden yayınla", true, false),
                        new SafeFix("MANUAL_ORDER_CONFIRM", "Siparişi manuel onayla", true, false)
                )
        );
    }

    private boolean hasOutboxInStatus(OutboxDiagnostic outbox, String status) {
        if (outbox == null || outbox.events() == null) return false;
        return outbox.events().stream().anyMatch(e -> status.equals(e.status()));
    }

    private OutboxEntry firstOutboxEvent(OutboxDiagnostic outbox) {
        if (outbox == null || outbox.events() == null || outbox.events().isEmpty()) return null;
        return outbox.events().getFirst();
    }
}
