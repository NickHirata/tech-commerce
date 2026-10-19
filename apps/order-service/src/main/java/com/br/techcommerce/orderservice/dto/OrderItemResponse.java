package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.OrderItem}
 */
public record OrderItemResponse(UUID id, UUID productId, Integer quantity,
                                BigDecimal unitPrice) implements Serializable {
}
