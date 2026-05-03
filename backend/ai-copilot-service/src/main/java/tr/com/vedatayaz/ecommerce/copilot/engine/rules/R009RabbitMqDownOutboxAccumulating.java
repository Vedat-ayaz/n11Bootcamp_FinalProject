package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-009: RabbitMQ DOWN + Outbox events PENDING > 0
 * Root cause: RabbitMQ erişilemediği için eventler birikti.
 */
@Component
public class R009RabbitMqDownOutboxAccumulating implements VedatIncidentRule {

    @Override public String ruleId() { return "R-009"; }
    @Override public int priority()  { return 9; }
    @Override public List<String> applicableIncidentTypes() { return List.of(); } // tüm tipler

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        boolean mqDown = ctx.rabbitmq() != null && !ctx.rabbitmq().brokerReachable();
        boolean outboxPending = hasPendingOutbox(ctx.paymentOutbox())
                || hasPendingOutbox(ctx.orderOutbox())
                || hasPendingOutbox(ctx.inventoryOutbox());
        return mqDown && outboxPending;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        long totalPending = countPending(ctx.paymentOutbox()) + countPending(ctx.orderOutbox()) + countPending(ctx.inventoryOutbox());

        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.HIGH,
                "RabbitMQ broker erişilemiyor — outbox eventleri publish edilemiyor ve birikmeye devam ediyor.",
                "RabbitMQ DOWN. Toplam " + totalPending + " outbox event birikiyor (payment + order + inventory servisleri).",
                List.of("rabbitmq", "payment-service", "order-service", "inventory-service"),
                List.of(
                        new Evidence("rabbitmq",     "RABBITMQ", "Broker erişilemiyor (vedat-rabbitmq:5672)"),
                        new Evidence("order-service","OUTBOX",   "PENDING outbox count: " + countPending(ctx.orderOutbox())),
                        new Evidence("payment-service","OUTBOX", "PENDING outbox count: " + countPending(ctx.paymentOutbox()))
                ),
                List.of(
                        "Docker: docker compose ps ile vedat-rabbitmq container durumunu kontrol edin",
                        "RabbitMQ Management UI'a erişmeyi deneyin (http://localhost:15672)",
                        "Container'ı yeniden başlatın: docker compose restart vedat-rabbitmq",
                        "Network partitioning kontrolü yapın",
                        "RabbitMQ yeniden ayağa kalktığında outbox publisher job otomatik publish edecek"
                ),
                List.of(
                        new SafeFix("RESTART_RABBITMQ", "RabbitMQ'yu yeniden başlat", true, false)
                )
        );
    }

    private boolean hasPendingOutbox(VedatIncidentContext.OutboxDiagnostic outbox) {
        if (outbox == null || outbox.events() == null) return false;
        return outbox.events().stream().anyMatch(e -> "PENDING".equals(e.status()));
    }

    private long countPending(VedatIncidentContext.OutboxDiagnostic outbox) {
        if (outbox == null || outbox.events() == null) return 0;
        return outbox.events().stream().filter(e -> "PENDING".equals(e.status())).count();
    }
}
