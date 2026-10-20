package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.application.event.OrderCreatedEvent;

/** Output port for publishing order creation events. */
public interface OrderCreatedEventPublisher {
    void publish(OrderCreatedEvent event);
}
