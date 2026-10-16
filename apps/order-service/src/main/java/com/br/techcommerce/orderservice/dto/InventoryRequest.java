package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Inventory}
 */
public record InventoryRequest(Integer quantity) implements Serializable {
}
