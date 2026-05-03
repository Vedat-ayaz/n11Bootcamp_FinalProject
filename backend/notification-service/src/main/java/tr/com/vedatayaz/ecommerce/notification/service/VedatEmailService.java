package tr.com.vedatayaz.ecommerce.notification.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import tr.com.vedatayaz.ecommerce.notification.log.VedatNotificationLog;
import tr.com.vedatayaz.ecommerce.notification.log.VedatNotificationLogRepository;

import java.util.Map;

/**
 * Vedat: HTML email servisi — Thymeleaf template versiyonlama + notification log.
 *
 * Template yolu: classpath:/templates/email/{version}/{templateName}.html
 * Örnek: "email/v1/order-confirmed"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatEmailService {

    /** Aktif template versiyonu — config ile override edilebilir */
    @Value("${vedat.notification.email-template-version:v1}")
    private String activeTemplateVersion;

    @Value("${vedat.notification.mail-from}")
    private String mailFrom;

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final VedatNotificationLogRepository logRepository;

    // ── Public API ────────────────────────────────────────────────────

    public void hosgeldinMail(String to, String firstName) {
        Map<String, Object> vars = Map.of("firstName", firstName,
                "templateVersion", activeTemplateVersion);
        htmlMailGonder(to, "Vedat E-Commerce'e Hoş Geldiniz",
                "welcome", vars,
                null, null, "USER_REGISTERED");
    }

    public void siparisOnayMaili(String to, String orderNumber, String totalAmount) {
        Map<String, Object> vars = Map.of(
                "userEmail", to,
                "orderNumber", orderNumber,
                "totalAmount", totalAmount,
                "templateVersion", activeTemplateVersion);
        htmlMailGonder(to, "Siparişiniz Onaylandı - " + orderNumber,
                "order-confirmed", vars,
                null, null, "ORDER_CREATED");
    }

    public void odemeBasarisizMail(String to, String orderNumber) {
        Map<String, Object> vars = Map.of(
                "orderNumber", orderNumber,
                "templateVersion", activeTemplateVersion);
        htmlMailGonder(to, "Ödeme Başarısız - " + orderNumber,
                "payment-failed", vars,
                null, null, "PAYMENT_FAILED");
    }

    // ── Core mail sender ──────────────────────────────────────────────

    /**
     * @param to            Alıcı e-posta
     * @param subject       Konu
     * @param templateName  Template adı (versiyonsuz, örn: "welcome")
     * @param variables     Thymeleaf context değişkenleri
     * @param userId        Kullanıcı ID (log için, nullable)
     * @param correlationId Trace ID (nullable)
     * @param eventType     Kaynak event tipi (nullable)
     */
    public void htmlMailGonder(String to, String subject, String templateName,
                                Map<String, Object> variables,
                                Long userId, String correlationId, String eventType) {

        String templatePath = "email/" + activeTemplateVersion + "/" + templateName;

        VedatNotificationLog notifLog = VedatNotificationLog.gonderimBaslat(
                to, "EMAIL", deriveTopicFromEvent(eventType),
                templateName, activeTemplateVersion, subject,
                userId, correlationId, eventType);

        try {
            // Thymeleaf render
            Context ctx = new Context();
            if (variables != null) variables.forEach(ctx::setVariable);

            String html = templateEngine.process(templatePath, ctx);

            // MIME e-posta gönder
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(mimeMessage);

            notifLog.gonderildi();
            log.info("Vedat: Email gönderildi — to={}, template={}/{}", to, activeTemplateVersion, templateName);

        } catch (Exception ex) {
            notifLog.basarisiz(ex.getMessage());
            log.error("Vedat: Email gönderilemedi — to={}, template={}, hata={}",
                    to, templateName, ex.getMessage(), ex);
        } finally {
            safeLogSave(notifLog);
        }
    }

    private void safeLogSave(VedatNotificationLog log2) {
        try {
            logRepository.save(log2);
        } catch (Exception ex) {
            log.warn("Vedat: Notification log kaydedilemedi — {}", ex.getMessage());
        }
    }

    private String deriveTopicFromEvent(String eventType) {
        if (eventType == null) return "SYSTEM";
        if (eventType.contains("ORDER") || eventType.contains("PAYMENT")) return "ORDER_UPDATES";
        if (eventType.contains("USER")) return "SECURITY_ALERTS";
        return "SYSTEM";
    }
}
