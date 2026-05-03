package tr.com.vedatayaz.ecommerce.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@Slf4j
public class VedatSlackService {

    private final RestTemplate restTemplate;

    @Value("${vedat.notification.slack-webhook-url:}")
    private String slackWebhookUrl;

    public VedatSlackService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public void mesajGonder(String mesaj) {
        if (!StringUtils.hasText(slackWebhookUrl)) {
            log.debug("Slack webhook URL tanımlı değil, mesaj atlandı: {}", mesaj);
            return;
        }
        try {
            restTemplate.postForObject(slackWebhookUrl, Map.of("text", mesaj), String.class);
            log.info("Slack mesajı gönderildi");
        } catch (Exception e) {
            log.error("Slack mesajı gönderilemedi: {}", e.getMessage(), e);
        }
    }

    public void yeniSiparisBildirimi(String orderNumber, String userEmail, String amount) {
        mesajGonder(String.format(":shopping_cart: *Yeni Sipariş!* `%s` - %s - `%s TRY`",
                orderNumber, userEmail, amount));
    }

    public void odemeOnaylandiBildirimi(String orderNumber, String amount) {
        mesajGonder(String.format(":white_check_mark: *Ödeme Onaylandı!* `%s` - `%s TRY`",
                orderNumber, amount));
    }

    public void kritikStokBildirimi(String productName, int remaining) {
        mesajGonder(String.format(":warning: *Kritik Stok!* `%s` - Kalan: %d",
                productName, remaining));
    }
}
