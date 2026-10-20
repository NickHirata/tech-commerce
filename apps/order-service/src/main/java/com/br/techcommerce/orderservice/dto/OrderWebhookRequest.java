package com.br.techcommerce.orderservice.dto;

import java.util.UUID;

public record OrderWebhookRequest(UUID orderId) {
}
