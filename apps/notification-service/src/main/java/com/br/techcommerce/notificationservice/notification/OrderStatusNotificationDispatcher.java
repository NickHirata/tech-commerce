package com.br.techcommerce.notificationservice.notification;

import com.br.techcommerce.notificationservice.messaging.OrderStatusNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
public class OrderStatusNotificationDispatcher {
    private static final Logger logger = LoggerFactory.getLogger(OrderStatusNotificationDispatcher.class);
    private final List<NotificationChannel> channels;

    public OrderStatusNotificationDispatcher(List<NotificationChannel> channels) {
        this.channels = channels;
    }

    public String dispatch(OrderStatusNotification notification) {
        if (channels.isEmpty()) {
            logger.warn("No notification channel enabled; order {} status {} was not sent",
                    notification.orderId(), notification.status());
            return "";
        }
        List<String> submittedChannels = new ArrayList<>();
        for (NotificationChannel channel : channels) {
            if (channel.send(notification)) {
                submittedChannels.add(channel.name());
            }
        }
        return String.join(",", submittedChannels);
    }
}
