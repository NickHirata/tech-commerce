package com.br.techcommerce.notificationservice.messaging;

import java.util.UUID;

public record OrderStatusNotification(UUID orderId, String status) {
}
