package tr.com.vedatayaz.ecommerce.payment.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

@Configuration
public class VedatRabbitConfig {

    @Bean
    public TopicExchange vedatExchange() {
        return new TopicExchange(VedatRabbitTopology.EXCHANGE_EVENTS, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter vedatMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate vedatRabbitTemplate(ConnectionFactory connectionFactory,
                                               Jackson2JsonMessageConverter converter) {
        var template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
