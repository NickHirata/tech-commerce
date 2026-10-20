package com.br.techcommerce.orderservice.application.event;

import com.br.techcommerce.orderservice.entity.OrderStatus;

import java.util.UUID;

public record OrderStatusChangedEvent(UUID orderId, OrderStatus status) {
}
