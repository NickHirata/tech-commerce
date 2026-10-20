package com.br.techcommerce.notificationservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusNotificationConsumer {
    private static final Logger logger = LoggerFactory.getLogger(OrderStatusNotificationConsumer.class);

    private final ObjectMapper objectMapper;

    public OrderStatusNotificationConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = NotificationRabbitConfig.ORDER_STATUS_CHANGED_QUEUE)
    public void consume(String payload) throws Exception {
        OrderStatusNotification notification = objectMapper.readValue(payload, OrderStatusNotification.class);
        logger.info("Order {} status changed to {}", notification.orderId(), notification.status());
    }
}
