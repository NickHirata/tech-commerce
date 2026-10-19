package com.br.techcommerce.orderservice.dto;

import java.util.UUID;

public record CartItemResponse(UUID productId, int quantity) {
}
