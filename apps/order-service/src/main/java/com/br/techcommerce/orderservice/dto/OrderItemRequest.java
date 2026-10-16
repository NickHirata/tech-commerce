package com.br.techcommerce.orderservice.dto;

import com.br.techcommerce.orderservice.entity.Product;

import java.io.Serializable;

/**
 * DTO for {@link com.br.techcommerce.orderservice.entity.OrderItem}
 */
public record OrderItemRequest(Product product, Integer quantity) implements Serializable {
}
