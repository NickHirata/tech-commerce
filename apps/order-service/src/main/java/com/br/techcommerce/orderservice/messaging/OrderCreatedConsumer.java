package com.br.techcommerce.orderservice.messaging;

import com.br.techcommerce.orderservice.port.in.OrderStockReservationUseCase;
import com.br.techcommerce.orderservice.application.exception.ConflictException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OrderCreatedConsumer {
    private final OrderStockReservationUseCase orderStockReservation;

    public OrderCreatedConsumer(OrderStockReservationUseCase orderStockReservation) {
        this.orderStockReservation = orderStockReservation;
    }

    @RabbitListener(queues = RabbitConfig.ORDER_CREATED_QUEUE)
    public void process(String orderIdMessage) {
        UUID orderId = UUID.fromString(orderIdMessage);
        try {
            orderStockReservation.reserveStock(orderId);
        } catch (ConflictException exception) {
            // Insufficient stock is a business failure; other errors are retried by Rabbit.
            orderStockReservation.failStockReservation(orderId);
        }
    }
}
