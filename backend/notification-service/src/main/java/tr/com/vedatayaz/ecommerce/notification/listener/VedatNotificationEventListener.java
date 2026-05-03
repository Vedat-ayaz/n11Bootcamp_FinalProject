package tr.com.vedatayaz.ecommerce.notification.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.OrderCreatedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.PaymentCompletedPayload;
import tr.com.vedatayaz.ecommerce.common.event.payload.UserRegisteredPayload;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;
import tr.com.vedatayaz.ecommerce.notification.feign.VedatPreferenceFeignClient;
import tr.com.vedatayaz.ecommerce.notification.service.VedatEmailService;
import tr.com.vedatayaz.ecommerce.notification.service.VedatSlackService;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class VedatNotificationEventListener {

    private final VedatEmailService emailService;
    private final VedatSlackService slackService;
    private final ObjectMapper objectMapper;
    private final VedatPreferenceFeignClient preferenceFeignClient;

    @RabbitListener(queues = VedatRabbitTopology.QUEUE_NOTIFICATION_EMAIL,
                    containerFactory = "rabbitListenerContainerFactory")
    public void emailEventIsleMail(Message message, Channel channel) throws IOException {
        try {
            Map<String, Object> envelope = objectMapper.readValue(message.getBody(), Map.class);
            String eventType = (String) envelope.get("eventType");
            Object payload = envelope.get("payload");

            log.info("Notification event alındı: eventType={}", eventType);

            switch (eventType) {
                case VedatEventTypes.USER_REGISTERED -> {
                    var p = objectMapper.convertValue(payload, UserRegisteredPayload.class);
                    emailService.hosgeldinMail(p.email(), p.firstName());
                }
                case VedatEventTypes.ORDER_CREATED -> {
                    var p = objectMapper.convertValue(payload, OrderCreatedPayload.class);
                    // Bildirim tercihi kontrolü
                    if (tercihKontrol(p.userId(), "EMAIL", "ORDER_UPDATES")) {
                        emailService.siparisOnayMaili(p.userEmail(), p.orderNumber(), p.totalAmount().toPlainString());
                    }
                    slackService.yeniSiparisBildirimi(p.orderNumber(), p.userEmail(), p.totalAmount().toPlainString());
                }
                case VedatEventTypes.PAYMENT_COMPLETED -> {
                    var p = objectMapper.convertValue(payload, PaymentCompletedPayload.class);
                    slackService.odemeOnaylandiBildirimi("sipariş", p.paidAmount().toPlainString());
                }
                case VedatEventTypes.PAYMENT_FAILED -> {
                    log.info("Ödeme başarısız event alındı");
                }
                default -> log.debug("İşlenmeyen event tipi: {}", eventType);
            }

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("Notification event işlenirken hata: {}", e.getMessage(), e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * Vedat: Kullanıcının bildirim tercihini kontrol et.
     * Feign çağrısı başarısız olursa varsayılan true döner (fail-open).
     */
    private boolean tercihKontrol(Long userId, String channel, String topic) {
        if (userId == null) return true;
        try {
            var response = preferenceFeignClient.gonderilmeliMi(userId, channel, topic);
            return response != null && Boolean.TRUE.equals(response.data());
        } catch (Exception ex) {
            log.warn("Vedat: Tercih kontrolü başarısız (fail-open) — userId={}, hata={}", userId, ex.getMessage());
            return true; // fail-open: hata olursa gönder
        }
    }
}
