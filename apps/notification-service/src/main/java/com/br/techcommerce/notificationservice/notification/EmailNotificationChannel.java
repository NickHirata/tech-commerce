package com.br.techcommerce.notificationservice.notification;

import com.br.techcommerce.notificationservice.messaging.OrderStatusNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "notifications.email", name = "enabled", havingValue = "true")
public class EmailNotificationChannel implements NotificationChannel {
    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationChannel.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationChannel(JavaMailSender mailSender,
                                    @Value("${notifications.email.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Override
    public String name() {
        return "email";
    }

    @Override
    public boolean send(OrderStatusNotification notification) {
        if (notification.customerEmail() == null || notification.customerEmail().isBlank()) {
            logger.warn("Skipping email for order {} because the customer has no email", notification.orderId());
            return false;
        }

        boolean confirmed = "CONFIRMED".equals(notification.status());
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(notification.customerEmail());
        message.setSubject(confirmed ? "Pedido confirmado" : "Pedido cancelado");
        message.setText(confirmed
                ? "Ola " + notification.customerName() + ", seu pedido " + notification.orderId()
                    + " foi confirmado e o estoque foi reservado."
                : "Ola " + notification.customerName() + ", seu pedido " + notification.orderId()
                    + " foi cancelado. Acesse sua conta para mais detalhes.");
        mailSender.send(message);
        return true;
    }
}
