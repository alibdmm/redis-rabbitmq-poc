package com.example.poc.order;

import com.example.poc.config.RabbitConfig;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final OrderService service;
    private final Duration delay;

    public OrderConsumer(OrderService service, @Value("${poc.processing-delay}") Duration delay) {
        this.service = service;
        this.delay = delay;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onOrderCreated(OrderCreated event) throws InterruptedException {
        log.info("Sipariş {} işleniyor", event.orderId());
        Thread.sleep(delay.toMillis());
        Order order = service.process(event.orderId());
        log.info("Sipariş {} sonucu: {}", order.getId(), order.getStatus());
    }
}
