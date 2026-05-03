package tr.com.vedatayaz.ecommerce.copilot.engine.rules;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult.*;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatIncidentRule;
import tr.com.vedatayaz.ecommerce.copilot.engine.VedatRuleMatch;

import java.util.List;

/**
 * R-004: Payment=FAILED + Inventory=RESERVED
 * Root cause: Ödeme başarısız ama stok serbest bırakılmamış — stok inconsistency.
 */
@Component
public class R004PaymentFailedStockNotReleased implements VedatIncidentRule {

    @Override public String ruleId() { return "R-004"; }
    @Override public int priority()  { return 4; }
    @Override public List<String> applicableIncidentTypes() { return List.of("STOCK_RESERVATION_PROBLEM", "PAYMENT_NOT_CONFIRMED"); }

    @Override
    public boolean matches(VedatIncidentContext ctx) {
        if (ctx.payment() == null || ctx.inventory() == null) return false;
        boolean paymentFailed = "FAILED".equals(ctx.payment().status())
                || "CANCELLED".equals(ctx.payment().status());
        boolean stockReserved = "RESERVED".equals(ctx.inventory().reservationStatus());
        return paymentFailed && stockReserved;
    }

    @Override
    public VedatRuleMatch apply(VedatIncidentContext ctx) {
        String orderId = ctx.order() != null ? ctx.order().orderId() : "?";

        return new VedatRuleMatch(
                ruleId(),
                VedatSeverity.HIGH,
                "Ödeme başarısız olduğu hâlde stok rezervasyonu serbest bırakılmamış — stok miktarı hatalı görünüyor.",
                "Order #" + orderId + ": Ödeme " + ctx.payment().status() + " durumunda ancak inventory rezervasyonu hâlâ RESERVED. Bu ürünler satılamıyor.",
                List.of("payment-service", "inventory-service", "order-service"),
                List.of(
                        new Evidence("payment-service",   "PAYMENT",   "Payment status: " + ctx.payment().status()),
                        new Evidence("inventory-service", "INVENTORY", "Reservation status: RESERVED (beklenen: RELEASED)"),
                        new Evidence("order-service",     "ORDER",     "Order status: " + (ctx.order() != null ? ctx.order().status() : "N/A"))
                ),
                List.of(
                        "inventory-service'de bu orderId için stok release işlemini manuel tetikleyin",
                        "StockReleased event'inin RabbitMQ'ya iletilip iletilmediğini kontrol edin",
                        "inventory-service outbox tablosunu inceleyin",
                        "Stok rakamlarının doğru olduğunu ürün bazında doğrulayın"
                ),
                List.of(
                        new SafeFix("RELEASE_STOCK_RESERVATION", "Stok rezervasyonunu serbest bırak", true, false)
                )
        );
    }
}
