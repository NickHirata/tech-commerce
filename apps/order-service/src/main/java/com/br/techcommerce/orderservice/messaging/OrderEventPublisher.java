package com.br.techcommerce.orderservice.messaging;

import com.br.techcommerce.orderservice.application.event.OrderCreatedEvent;
import com.br.techcommerce.orderservice.application.event.OrderStatusChangedEvent;
import com.br.techcommerce.orderservice.entity.OrderStatus;
import com.br.techcommerce.orderservice.entity.OutboxEvent;
import com.br.techcommerce.orderservice.port.out.OrderCreatedEventPublisher;
import com.br.techcommerce.orderservice.port.out.OrderStatusEventPublisher;
import com.br.techcommerce.orderservice.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class OrderEventPublisher implements OrderCreatedEventPublisher, OrderStatusEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxRepository;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate, ApplicationEventPublisher applicationEventPublisher,
                               ObjectMapper objectMapper, OutboxEventRepository outboxRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.applicationEventPublisher = applicationEventPublisher;
        this.objectMapper = objectMapper;
        this.outboxRepository = outboxRepository;
    }

    @Override
    public void publish(OrderCreatedEvent event) {
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publish(OrderStatusChangedEvent event) {
        if (event.status() != OrderStatus.CONFIRMED && event.status() != OrderStatus.CANCELLED) {
            return;
        }
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setId(event.eventId());
            outboxEvent.setEventType(event.status().name());
            outboxEvent.setAggregateId(event.orderId());
            outboxEvent.setPayload(objectMapper.writeValueAsString(event));
            outboxEvent.setCreatedAt(OffsetDateTime.now());
            outboxEvent.setNextAttemptAt(OffsetDateTime.now());
            outboxRepository.save(outboxEvent);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize order status event", exception);
        }
    }

    /** Publish only after the database transaction that saves the order commits. */
    @TransactionalEventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.ORDER_CREATED_QUEUE, event.orderId().toString());
    }

}
