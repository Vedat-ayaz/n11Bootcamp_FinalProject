package tr.com.vedatayaz.ecommerce.notification.config;

import org.springframework.amqp.core.*;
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
    public Queue vedatNotificationEmailQueue() {
        return QueueBuilder.durable(VedatRabbitTopology.QUEUE_NOTIFICATION_EMAIL).build();
    }

    @Bean
    public Queue vedatNotificationSlackQueue() {
        return QueueBuilder.durable(VedatRabbitTopology.QUEUE_NOTIFICATION_SLACK).build();
    }

    @Bean
    public Binding emailQueueBinding(Queue vedatNotificationEmailQueue, TopicExchange vedatExchange) {
        return BindingBuilder.bind(vedatNotificationEmailQueue)
                .to(vedatExchange)
                .with("vedat.#");
    }

    @Bean
    public Binding slackQueueBinding(Queue vedatNotificationSlackQueue, TopicExchange vedatExchange) {
        return BindingBuilder.bind(vedatNotificationSlackQueue)
                .to(vedatExchange)
                .with("vedat.order.#");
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
