package com.br.techcommerce.orderservice.dto;

import com.br.techcommerce.orderservice.entity.OrderStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Order}
 */
public record OrderResponse(UUID id, UUID userId, OrderStatus status, BigDecimal totalAmount,
                            List<OrderItemResponse> items, OffsetDateTime createdAt) implements Serializable {
}
