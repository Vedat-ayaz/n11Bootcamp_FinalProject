package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-005: Order=CONFIRMED + Notification outbox PENDING/FAILED
 */
@Component
public class R005NotificationOutboxFailed implements VedatIncidentRule {

    @Override public String ruleId() { return "R-005"; }
    @Override public int priority()  { return 5; }
    @Override public List<String> applicableIncidentTypes() { return List.of("NOTIFICATION_NOT_SENT"); }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.order() == null) return false;
        boolean orderConfirmed = "CONFIRMED".equals(ctx.order().status())
                || "PREPARING".equals(ctx.order().status())
                || "SHIPPED".equals(ctx.order().status());
        boolean notifStuck = hasOutboxStuck(ctx.orderOutbox());
        return orderConfirmed && notifStuck;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        var stuck = ctx.orderOutbox() != null ? ctx.orderOutbox().events().stream()
                .filter(e -> List.of("PENDING","FAILED","DEAD").contains(e.status()))
                .findFirst().orElse(null) : null;

        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.MEDIUM,
                "Sipariş onaylandı ancak bildirim event'i outbox'ta takıldı — kullanıcıya e-posta/SMS gönderilmedi.",
                "Order #" + ctx.order().orderId() + " CONFIRMED durumunda ama notification outbox event'i " +
                        (stuck != null ? stuck.status() : "STUCK") + " durumda.",
                List.of("order-service", "notification-service", "rabbitmq"),
                List.of(
                        new Evidence("order-service",        "ORDER",  "Order status: " + ctx.order().status()),
                        new Evidence("order-service",        "OUTBOX", "Notification outbox event: " + (stuck != null ? stuck.status() : "?")),
                        new Evidence("notification-service", "LOG",    "Bildirim gönderim kaydı bulunamadı")
                ),
                List.of(
                        "notification-service'in UP durumda olduğunu kontrol edin",
                        "MailHog/SMTP konfigürasyonunu doğrulayın",
                        "RabbitMQ notification exchange'ini kontrol edin",
                        "Outbox event'ini manuel olarak yeniden tetikleyin"
                ),
                List.of(
                        new SafeFix("RESEND_NOTIFICATION", "Bildirimi yeniden gönder", true, false)
                )
        );
    }

    private boolean hasOutboxStuck(VedatIncidentContext.OutboxDiagnostic outbox) {
        if (outbox == null || outbox.events() == null) return false;
        return outbox.events().stream()
                .anyMatch(e -> List.of("PENDING","FAILED","DEAD").contains(e.status()));
    }
}
