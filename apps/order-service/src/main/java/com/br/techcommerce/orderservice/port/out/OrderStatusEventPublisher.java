package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.application.event.OrderStatusChangedEvent;

public interface OrderStatusEventPublisher {
    void publish(OrderStatusChangedEvent event);
}
