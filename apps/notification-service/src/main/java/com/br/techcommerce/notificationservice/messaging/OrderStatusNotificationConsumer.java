package com.br.techcommerce.notificationservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.br.techcommerce.notificationservice.notification.OrderStatusNotificationDispatcher;
import com.br.techcommerce.notificationservice.persistence.NotificationReceipt;
import com.br.techcommerce.notificationservice.persistence.NotificationReceiptRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Component
public class OrderStatusNotificationConsumer {
    private static final Logger logger = LoggerFactory.getLogger(OrderStatusNotificationConsumer.class);

    private final ObjectMapper objectMapper;
    private final OrderStatusNotificationDispatcher dispatcher;
    private final NotificationReceiptRepository receiptRepository;

    public OrderStatusNotificationConsumer(ObjectMapper objectMapper,
                                           OrderStatusNotificationDispatcher dispatcher,
                                           NotificationReceiptRepository receiptRepository) {
        this.objectMapper = objectMapper;
        this.dispatcher = dispatcher;
        this.receiptRepository = receiptRepository;
    }

    @RabbitListener(queues = NotificationRabbitConfig.ORDER_STATUS_CHANGED_QUEUE)
    @Transactional
    public void consume(String payload) throws Exception {
        OrderStatusNotification notification = objectMapper.readValue(payload, OrderStatusNotification.class);
        if (receiptRepository.existsById(notification.eventId())) {
            logger.info("Skipping already processed notification event {}", notification.eventId());
            return;
        }
        logger.info("Order {} status changed to {}", notification.orderId(), notification.status());
        String submittedChannels = dispatcher.dispatch(notification);

        NotificationReceipt receipt = new NotificationReceipt();
        receipt.setEventId(notification.eventId());
        receipt.setOrderId(notification.orderId());
        receipt.setStatus(notification.status());
        receipt.setProcessedAt(OffsetDateTime.now());
        receipt.setSubmittedChannels(submittedChannels);
        receiptRepository.save(receipt);
    }
}
