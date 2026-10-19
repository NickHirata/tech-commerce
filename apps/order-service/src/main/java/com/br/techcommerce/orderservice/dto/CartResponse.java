package com.br.techcommerce.orderservice.dto;

import java.util.List;
import java.util.UUID;

public record CartResponse(UUID userId, List<CartItemResponse> items) {
}
