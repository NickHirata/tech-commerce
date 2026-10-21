package com.br.techcommerce.orderservice.application.event;

import com.br.techcommerce.orderservice.entity.OrderStatus;

import java.util.UUID;

public record OrderStatusChangedEvent(UUID eventId, UUID orderId, OrderStatus status, String customerName,
                                      String customerEmail, String customerPhone, boolean whatsappOptIn) {
}
