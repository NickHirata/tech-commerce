package com.br.techcommerce.notificationservice.notification;

import com.br.techcommerce.notificationservice.messaging.OrderStatusNotification;

public interface NotificationChannel {
    String name();

    boolean send(OrderStatusNotification notification);
}
