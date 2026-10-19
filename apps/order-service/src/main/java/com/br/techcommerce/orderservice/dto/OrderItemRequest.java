package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.OrderItem}
 */
public record OrderItemRequest(UUID productId, Integer quantity) implements Serializable {
}
