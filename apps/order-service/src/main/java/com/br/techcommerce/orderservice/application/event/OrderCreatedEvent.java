package com.br.techcommerce.orderservice.application.event;

import java.util.UUID;

/** Application event raised after an order is created. */
public record OrderCreatedEvent(UUID orderId) {
}
