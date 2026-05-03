package tr.com.vedatayaz.ecommerce.user.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.common.event.payload.UserRegisteredPayload;
import tr.com.vedatayaz.ecommerce.user.config.VedatRabbitConfig;
import tr.com.vedatayaz.ecommerce.user.service.VedatUserProfileServiceImpl;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class VedatUserEventListener {

    private final VedatUserProfileServiceImpl profileService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = VedatRabbitConfig.QUEUE_USER_REGISTERED)
    public void kullaniciKayitEventIsleMail(Message message, Channel channel) throws IOException {
        try {
            Map<String, Object> envelope = objectMapper.readValue(message.getBody(), Map.class);
            Object payload = envelope.get("payload");
            var p = objectMapper.convertValue(payload, UserRegisteredPayload.class);

            profileService.profilOlusturVeyaGetir(p.userId(), p.email());
            log.info("Kullanıcı profili oluşturuldu event ile: userId={}", p.userId());

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("UserRegistered event işlenemedi: {}", e.getMessage(), e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}
