package tr.com.vedatayaz.ecommerce.product.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

@Configuration
public class VedatRabbitConfig {

    @Bean
    public TopicExchange vedatEventsExchange() {
        return new TopicExchange(VedatRabbitTopology.EXCHANGE_EVENTS, true, false);
    }

    @Bean
    public MessageConverter vedatJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate vedatRabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(cf);
        template.setMessageConverter(converter);
        return template;
    }
}
