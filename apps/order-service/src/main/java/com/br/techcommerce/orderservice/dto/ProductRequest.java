package com.br.techcommerce.orderservice.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.Product}
 */
public record ProductRequest(String name, String description, BigDecimal price, String sku, Integer initialStock,
                             Boolean active) implements Serializable {
}
