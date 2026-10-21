package com.br.techcommerce.notificationservice.messaging;

import java.util.UUID;

public record OrderStatusNotification(UUID eventId, UUID orderId, String status, String customerName,
                                      String customerEmail, String customerPhone, boolean whatsappOptIn) {
}
