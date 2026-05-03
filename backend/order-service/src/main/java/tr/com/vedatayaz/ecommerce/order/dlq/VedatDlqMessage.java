package tr.com.vedatayaz.ecommerce.order.dlq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * Vedat: RabbitMQ Management HTTP API'den dönen DLQ mesaj DTO'su.
 * /api/queues/{vhost}/{queue}/get endpoint'inden deserialize edilir.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VedatDlqMessage {

    @JsonProperty("payload")
    private String payload;

    @JsonProperty("payload_encoding")
    private String payloadEncoding;

    @JsonProperty("routing_key")
    private String routingKey;

    @JsonProperty("exchange")
    private String exchange;

    @JsonProperty("redelivered")
    private boolean redelivered;

    @JsonProperty("message_count")
    private int messageCount;

    @JsonProperty("properties")
    private Map<String, Object> properties;
}
