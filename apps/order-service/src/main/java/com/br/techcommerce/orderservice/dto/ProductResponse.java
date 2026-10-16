package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Product}
 */
public record ProductResponse(UUID id, String name, String description, BigDecimal price, String sku, Boolean active, Integer availableStock,
                              OffsetDateTime createdAt) implements Serializable {
}
