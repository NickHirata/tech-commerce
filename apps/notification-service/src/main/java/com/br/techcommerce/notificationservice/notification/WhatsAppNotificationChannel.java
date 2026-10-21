package com.br.techcommerce.notificationservice.notification;

import com.br.techcommerce.notificationservice.messaging.OrderStatusNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(prefix = "notifications.whatsapp", name = "enabled", havingValue = "true")
public class WhatsAppNotificationChannel implements NotificationChannel {
    private static final Logger logger = LoggerFactory.getLogger(WhatsAppNotificationChannel.class);

    private final RestClient restClient;
    private final String phoneNumberId;
    private final String accessToken;
    private final String graphApiVersion;
    private final String language;
    private final String confirmedTemplate;
    private final String cancelledTemplate;

    public WhatsAppNotificationChannel(RestClient.Builder restClientBuilder,
                                       @Value("${notifications.whatsapp.phone-number-id}") String phoneNumberId,
                                       @Value("${notifications.whatsapp.access-token}") String accessToken,
                                       @Value("${notifications.whatsapp.graph-api-version}") String graphApiVersion,
                                       @Value("${notifications.whatsapp.language:pt_BR}") String language,
                                       @Value("${notifications.whatsapp.confirmed-template:order_confirmed}") String confirmedTemplate,
                                       @Value("${notifications.whatsapp.cancelled-template:order_cancelled}") String cancelledTemplate) {
        this.restClient = restClientBuilder.build();
        this.phoneNumberId = phoneNumberId;
        this.accessToken = accessToken;
        this.graphApiVersion = graphApiVersion;
        this.language = language;
        this.confirmedTemplate = confirmedTemplate;
        this.cancelledTemplate = cancelledTemplate;
    }

    @Override
    public String name() {
        return "whatsapp";
    }

    @Override
    public boolean send(OrderStatusNotification notification) {
        if (!notification.whatsappOptIn()) {
            logger.info("Skipping WhatsApp for order {} because the customer did not opt in", notification.orderId());
            return false;
        }
        if (notification.customerPhone() == null || notification.customerPhone().isBlank()) {
            logger.warn("Skipping WhatsApp for order {} because the customer has no phone", notification.orderId());
            return false;
        }

        String template = "CONFIRMED".equals(notification.status()) ? confirmedTemplate : cancelledTemplate;
        String recipient = notification.customerPhone().replaceAll("\\D", "");
        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", recipient,
                "type", "template",
                "template", Map.of(
                        "name", template,
                        "language", Map.of("code", language),
                        "components", List.of(Map.of(
                                "type", "body",
                                "parameters", List.of(Map.of("type", "text", "text", notification.orderId().toString()))
                        ))
                )
        );

        restClient.post()
                .uri("https://graph.facebook.com/{version}/{phoneNumberId}/messages", graphApiVersion, phoneNumberId)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .body(body)
                .retrieve()
                .toBodilessEntity();
        return true;
    }
}
