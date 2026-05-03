package tr.com.vedatayaz.ecommerce.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.UserRegisteredPayload;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

/**
 * Vedat: auth-service'in bildirim gonderme noktasi.
 * - Sifre sifirlama maili dogrudan SMTP (Mailhog) ile gonderiliyor (kullanicinin
 *   kayit asamasinda hemen ihtiyac duyulmasi sebebiyle).
 * - User registered event'i RabbitMQ'ya yayinlaniyor; notification-service
 *   hosgeldin maili / Slack mesajini buradan tuketir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatNotificationGateway {

    private final JavaMailSender mailSender;
    private final RabbitTemplate rabbitTemplate;

    @Value("${vedat.mail.from}")
    private String gondericiAdresi;

    @Value("${vedat.mail.reset-password-link-base}")
    private String sifreSifirlamaLinkTabani;

    public void sifreSifirlamaMailiGonder(String email, String token) {
        String link = sifreSifirlamaLinkTabani + "?token=" + token;
        SimpleMailMessage mesaj = new SimpleMailMessage();
        mesaj.setFrom(gondericiAdresi);
        mesaj.setTo(email);
        mesaj.setSubject("Vedat E-Commerce - Sifre Sifirlama");
        mesaj.setText("""
                Merhaba,

                Sifrenizi sifirlamak icin asagidaki linke tiklayin (15 dakika gecerlidir):

                %s

                Eger bu istegi siz yapmadiysaniz mesaji yok sayabilirsiniz.

                Vedat E-Commerce
                """.formatted(link));
        try {
            mailSender.send(mesaj);
            log.info("Vedat: sifre sifirlama maili gonderildi - {}", email);
        } catch (Exception ex) {
            log.error("Vedat: sifre sifirlama maili gonderilemedi - {}", ex.getMessage());
        }
    }

    public void kullaniciKaydiEventiYayinla(Long userId, String email, String firstName, String lastName) {
        var payload = new UserRegisteredPayload(userId, email, firstName, lastName);
        var envelope = VedatEventEnvelope.of(VedatEventTypes.USER_REGISTERED, MDC.get("correlationId"), payload);
        rabbitTemplate.convertAndSend(
                VedatRabbitTopology.EXCHANGE_EVENTS,
                VedatRabbitTopology.RK_USER_REGISTERED,
                envelope
        );
        log.info("Vedat: USER_REGISTERED event yayinlandi - userId={}", userId);
    }
}
