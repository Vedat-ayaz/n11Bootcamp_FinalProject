package tr.com.vedatayaz.ecommerce.user.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

@Configuration
public class VedatRabbitConfig {

    public static final String QUEUE_USER_REGISTERED = "vedat.user.registered.user-service.q";

    @Bean
    public TopicExchange vedatExchange() {
        return new TopicExchange(VedatRabbitTopology.EXCHANGE_EVENTS, true, false);
    }

    @Bean
    public Queue vedatUserRegisteredQueue() {
        return QueueBuilder.durable(QUEUE_USER_REGISTERED).build();
    }

    @Bean
    public Binding userRegisteredBinding(Queue vedatUserRegisteredQueue, TopicExchange vedatExchange) {
        return BindingBuilder.bind(vedatUserRegisteredQueue)
                .to(vedatExchange)
                .with(VedatRabbitTopology.RK_USER_REGISTERED);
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
