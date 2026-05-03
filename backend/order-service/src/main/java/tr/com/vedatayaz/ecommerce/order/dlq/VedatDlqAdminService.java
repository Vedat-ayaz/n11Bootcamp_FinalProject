package tr.com.vedatayaz.ecommerce.order.dlq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Vedat: DLQ (Dead Letter Queue) yönetim servisi.
 *
 * RabbitMQ Management HTTP API üzerinden:
 *  - DLQ'daki mesaj sayısını sorgular
 *  - Mesajları listeler (peek)
 *  - Mesajları orijinal exchange'e yeniden yönlendirir (requeue)
 *  - Mesajları siler (purge)
 */
@Slf4j
@Service
public class VedatDlqAdminService {

    private final RabbitTemplate rabbitTemplate;
    private final RestTemplate   restTemplate;
    private final String         managementBaseUrl;
    private final String         basicAuthHeader;
    private final String         vhost;

    public VedatDlqAdminService(
            RabbitTemplate rabbitTemplate,
            @Value("${vedat.rabbitmq.management-url:http://vedat-rabbitmq:15672}") String managementUrl,
            @Value("${spring.rabbitmq.username:vedat}")  String username,
            @Value("${spring.rabbitmq.password:vedat123}") String password,
            @Value("${spring.rabbitmq.virtual-host:/}") String vhost) {

        this.rabbitTemplate    = rabbitTemplate;
        this.restTemplate      = new RestTemplate();
        this.managementBaseUrl = managementUrl;
        this.vhost             = vhost.equals("/") ? "%2F" : vhost;
        this.basicAuthHeader   = "Basic " +
                Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    /** DLQ'daki mesaj sayısını döner. */
    public long dlqMesajSayisi() {
        try {
            String url = managementBaseUrl + "/api/queues/" + vhost + "/" + VedatRabbitTopology.QUEUE_DLQ;
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    url, HttpMethod.GET, authHeader(), new ParameterizedTypeReference<>() {});

            if (resp.getBody() != null) {
                Object count = resp.getBody().get("messages");
                return count instanceof Number n ? n.longValue() : 0L;
            }
        } catch (Exception ex) {
            log.warn("Vedat: DLQ mesaj sayısı alınamadı - {}", ex.getMessage());
        }
        return -1L;
    }

    /**
     * DLQ'dan en fazla `count` mesajı getirir (mesajları kuyruktan çıkarmaz).
     * RabbitMQ Management API /get endpoint'i kullanılır.
     */
    public List<VedatDlqMessage> dlqMesajlariniGetir(int count) {
        try {
            String url = managementBaseUrl + "/api/queues/" + vhost + "/" +
                    VedatRabbitTopology.QUEUE_DLQ + "/get";

            Map<String, Object> body = Map.of(
                    "count",    count,
                    "ackmode",  "ack_requeue_true",  // peek — geri koyar
                    "encoding", "auto",
                    "truncate", 50000
            );

            ResponseEntity<List<VedatDlqMessage>> resp = restTemplate.exchange(
                    url, HttpMethod.POST,
                    new HttpEntity<>(body, authHeaders()),
                    new ParameterizedTypeReference<>() {});

            return resp.getBody() != null ? resp.getBody() : List.of();

        } catch (Exception ex) {
            log.error("Vedat: DLQ mesajları alınamadı", ex);
            return List.of();
        }
    }

    /**
     * DLQ'dan tek mesajı alıp orijinal exchange'e yeniden gönderir.
     * routingKey parametresi mesajın orijinal routing key'idir.
     */
    public boolean mesajiYenidenGonder(String routingKey) {
        try {
            Message dlqMessage = rabbitTemplate.receive(VedatRabbitTopology.QUEUE_DLQ, 3000);
            if (dlqMessage == null) {
                log.warn("Vedat: DLQ boş veya mesaj alınamadı");
                return false;
            }

            rabbitTemplate.send(VedatRabbitTopology.EXCHANGE_EVENTS, routingKey, dlqMessage);
            log.info("Vedat: DLQ mesajı yeniden gönderildi - routingKey={}", routingKey);
            return true;

        } catch (Exception ex) {
            log.error("Vedat: DLQ requeue hatası - routingKey={}", routingKey, ex);
            return false;
        }
    }

    /**
     * DLQ'yu tamamen temizler (tüm mesajları siler).
     * DİKKAT: Geri alınamaz işlem!
     */
    public boolean dlqTemizle() {
        try {
            String url = managementBaseUrl + "/api/queues/" + vhost + "/" +
                    VedatRabbitTopology.QUEUE_DLQ + "/contents";
            restTemplate.exchange(url, HttpMethod.DELETE, authHeader(), Void.class);
            log.warn("Vedat: DLQ tamamen temizlendi!");
            return true;
        } catch (Exception ex) {
            log.error("Vedat: DLQ temizleme hatası", ex);
            return false;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private HttpEntity<Void> authHeader() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, basicAuthHeader);
        return new HttpEntity<>(headers);
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, basicAuthHeader);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
