package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Inventory}
 */
public record InventoryResponse(UUID id, UUID productId, Integer quantity,
                                OffsetDateTime updatedAt) implements Serializable {
}
