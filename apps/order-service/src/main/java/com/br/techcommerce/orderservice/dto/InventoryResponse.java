package com.br.techcommerce.orderservice.dto;

import com.br.techcommerce.orderservice.entity.Product;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Inventory}
 */
public record InventoryResponse(UUID id, Product product, Integer quantity,
                                OffsetDateTime updatedAt) implements Serializable {
}
