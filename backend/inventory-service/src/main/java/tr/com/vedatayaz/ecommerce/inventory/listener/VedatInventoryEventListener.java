package tr.com.vedatayaz.ecommerce.inventory.listener;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.OrderCreatedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentCompletedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentFailedPayload;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryService;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransaction;
import tr.com.vedatayaz.ecommerce.inventory.transaction.VedatInventoryTransactionType;

/**
 * Vedat: order/payment event'lerini dinler ve audit log kaydi olusturur.
 * Asenkron - product-service'in stok mantigina dokunmaz, sadece izler.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatInventoryEventListener {

    private final VedatInventoryService inventoryService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = VedatRabbitTopology.QUEUE_INVENTORY_PAYMENT)
    public void onEventReceived(VedatEventEnvelope<Object> envelope) {
        try {
            String eventType = envelope.eventType();
            String correlationId = envelope.correlationId();
            log.debug("Vedat: inventory event geldi - {}", eventType);

            switch (eventType) {
                case VedatEventTypes.ORDER_CREATED       -> handleOrderCreated(envelope, correlationId);
                case VedatEventTypes.ORDER_CANCELLED     -> handleOrderCancelled(envelope, correlationId);
                case VedatEventTypes.PAYMENT_COMPLETED   -> handlePaymentCompleted(envelope, correlationId);
                case VedatEventTypes.PAYMENT_FAILED      -> handlePaymentFailed(envelope, correlationId);
                default -> log.debug("Vedat: bilinmeyen event tipi atlandi - {}", eventType);
            }
        } catch (Exception ex) {
            // Vedat: listener exception firlatirsa requeue olur. Production'da DLQ onerilir.
            log.error("Vedat: inventory event islenirken hata - {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    private void handleOrderCreated(VedatEventEnvelope<Object> env, String cid) {
        OrderCreatedPayload p = objectMapper.convertValue(env.payload(),
                new TypeReference<>() {});
        if (p.items() == null) return;
        for (var kalem : p.items()) {
            inventoryService.kayitOlustur(VedatInventoryTransaction.builder()
                    .productId(kalem.productId())
                    .type(VedatInventoryTransactionType.RESERVATION)
                    .quantity(kalem.quantity())
                    .reason("Siparis olusturuldu - " + p.orderNumber())
                    .referenceType("ORDER")
                    .referenceId(p.orderId())
                    .correlationId(cid)
                    .build());
        }
    }

    private void handleOrderCancelled(VedatEventEnvelope<Object> env, String cid) {
        OrderCreatedPayload p = objectMapper.convertValue(env.payload(),
                new TypeReference<>() {});
        if (p.items() == null) return;
        for (var kalem : p.items()) {
            inventoryService.kayitOlustur(VedatInventoryTransaction.builder()
                    .productId(kalem.productId())
                    .type(VedatInventoryTransactionType.RESERVATION_RELEASE)
                    .quantity(kalem.quantity())
                    .reason("Siparis iptal edildi")
                    .referenceType("ORDER")
                    .referenceId(p.orderId())
                    .correlationId(cid)
                    .build());
        }
    }

    private void handlePaymentCompleted(VedatEventEnvelope<Object> env, String cid) {
        PaymentCompletedPayload p = objectMapper.convertValue(env.payload(),
                new TypeReference<>() {});
        // Vedat: payload'da urun kalemleri yok; orderId ile log kaydi atiyoruz.
        // Production'da OrderCreated event'inden gelen kalemleri cache'leyip burada kullanmak ideal.
        inventoryService.kayitOlustur(VedatInventoryTransaction.builder()
                .productId(0L) // SALE summary
                .type(VedatInventoryTransactionType.SALE)
                .quantity(0)
                .reason("Odeme basarili - tutar=" + p.paidAmount())
                .referenceType("ORDER")
                .referenceId(p.orderId())
                .correlationId(cid)
                .build());
    }

    private void handlePaymentFailed(VedatEventEnvelope<Object> env, String cid) {
        PaymentFailedPayload p = objectMapper.convertValue(env.payload(),
                new TypeReference<>() {});
        inventoryService.kayitOlustur(VedatInventoryTransaction.builder()
                .productId(0L)
                .type(VedatInventoryTransactionType.RESERVATION_RELEASE)
                .quantity(0)
                .reason("Odeme basarisiz: " + p.reason())
                .referenceType("ORDER")
                .referenceId(p.orderId())
                .correlationId(cid)
                .build());
    }
}
