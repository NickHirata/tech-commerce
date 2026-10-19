package com.br.techcommerce.orderservice.dto;

import java.util.UUID;

public record CartItemRequest(UUID productId, Integer quantity) {
}
