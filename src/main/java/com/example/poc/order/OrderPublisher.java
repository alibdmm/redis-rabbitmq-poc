package com.example.poc.order;

import com.example.poc.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderPublisher {

    private final RabbitTemplate rabbit;

    public OrderPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    /** Varsayılan faz AFTER_COMMIT: consumer, henüz kaydedilmemiş bir siparişi aramaz. */
    @TransactionalEventListener
    public void publish(OrderCreated event) {
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.QUEUE, event);
    }
}
