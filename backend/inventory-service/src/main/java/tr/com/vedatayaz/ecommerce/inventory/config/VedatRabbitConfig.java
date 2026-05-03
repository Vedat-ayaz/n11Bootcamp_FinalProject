package tr.com.vedatayaz.ecommerce.inventory.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;

/**
 * Vedat: inventory-service'in dinleyecegi queue'lar.
 * - vedat.inventory.payment.q: PAYMENT_COMPLETED + PAYMENT_FAILED + ORDER_CREATED + ORDER_CANCELLED
 */
@Configuration
public class VedatRabbitConfig {

    @Bean
    public TopicExchange vedatEventsExchange() {
        return new TopicExchange(VedatRabbitTopology.EXCHANGE_EVENTS, true, false);
    }

    @Bean
    public Queue vedatInventoryPaymentQueue() {
        return new Queue(VedatRabbitTopology.QUEUE_INVENTORY_PAYMENT, true);
    }

    @Bean
    public Binding bindOrderCreated(Queue vedatInventoryPaymentQueue, TopicExchange vedatEventsExchange) {
        return BindingBuilder.bind(vedatInventoryPaymentQueue).to(vedatEventsExchange).with(VedatRabbitTopology.RK_ORDER_CREATED);
    }

    @Bean
    public Binding bindOrderCancelled(Queue vedatInventoryPaymentQueue, TopicExchange vedatEventsExchange) {
        return BindingBuilder.bind(vedatInventoryPaymentQueue).to(vedatEventsExchange).with(VedatRabbitTopology.RK_ORDER_CANCELLED);
    }

    @Bean
    public Binding bindPaymentCompleted(Queue vedatInventoryPaymentQueue, TopicExchange vedatEventsExchange) {
        return BindingBuilder.bind(vedatInventoryPaymentQueue).to(vedatEventsExchange).with(VedatRabbitTopology.RK_PAYMENT_COMPLETED);
    }

    @Bean
    public Binding bindPaymentFailed(Queue vedatInventoryPaymentQueue, TopicExchange vedatEventsExchange) {
        return BindingBuilder.bind(vedatInventoryPaymentQueue).to(vedatEventsExchange).with(VedatRabbitTopology.RK_PAYMENT_FAILED);
    }

    @Bean
    public MessageConverter vedatJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate vedatRabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate t = new RabbitTemplate(cf);
        t.setMessageConverter(converter);
        return t;
    }
}
