package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * DTO for creating an {@link com.br.techcommerce.orderservice.entity.Order}.
 */
public record OrderRequest(UUID userId, List<OrderItemRequest> items, boolean fromCart) implements Serializable {

    public OrderRequest(UUID userId, List<OrderItemRequest> items) {
        this(userId, items, false);
    }
}
