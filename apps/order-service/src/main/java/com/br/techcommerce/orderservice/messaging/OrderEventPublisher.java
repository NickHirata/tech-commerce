package com.br.techcommerce.orderservice.messaging;

import com.br.techcommerce.orderservice.application.event.OrderCreatedEvent;
import com.br.techcommerce.orderservice.application.event.OrderStatusChangedEvent;
import com.br.techcommerce.orderservice.port.out.OrderCreatedEventPublisher;
import com.br.techcommerce.orderservice.port.out.OrderStatusEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderEventPublisher implements OrderCreatedEventPublisher, OrderStatusEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ObjectMapper objectMapper;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate, ApplicationEventPublisher applicationEventPublisher,
                               ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.applicationEventPublisher = applicationEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(OrderCreatedEvent event) {
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publish(OrderStatusChangedEvent event) {
        applicationEventPublisher.publishEvent(event);
    }

    /** Publish only after the database transaction that saves the order commits. */
    @TransactionalEventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.ORDER_CREATED_QUEUE, event.orderId().toString());
    }

    @TransactionalEventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.ORDER_STATUS_CHANGED_QUEUE, objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize order status event", exception);
        }
    }
}
