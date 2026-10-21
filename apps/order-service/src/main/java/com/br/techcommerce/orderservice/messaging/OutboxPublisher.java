package com.br.techcommerce.orderservice.messaging;

import com.br.techcommerce.orderservice.entity.OutboxEvent;
import com.br.techcommerce.orderservice.repository.OutboxEventRepository;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {
    private static final int CONFIRM_TIMEOUT_SECONDS = 10;
    private static final int MAX_RETRY_SECONDS = 300;

    private final OutboxEventRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxEventRepository outboxRepository, RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.publish-interval-ms:1000}")
    public void publishPendingEvents() {
        for (OutboxEvent event : outboxRepository
                .findTop100ByPublishedAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(OffsetDateTime.now())) {
            publish(event);
        }
    }

    private void publish(OutboxEvent event) {
        try {
            CorrelationData correlation = new CorrelationData(event.getId().toString());
            rabbitTemplate.convertAndSend("", RabbitConfig.ORDER_STATUS_CHANGED_QUEUE,
                    event.getPayload(), message -> {
                        message.getMessageProperties().setMessageId(event.getId().toString());
                        message.getMessageProperties().setContentType("application/json");
                        return message;
                    }, correlation);

            CorrelationData.Confirm confirm = correlation.getFuture()
                    .get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!confirm.isAck()) {
                throw new IllegalStateException("RabbitMQ rejected event: " + confirm.getReason());
            }
            if (correlation.getReturned() != null) {
                throw new IllegalStateException("RabbitMQ did not route event to a queue");
            }

            event.setPublishedAt(OffsetDateTime.now());
            event.setPayload("{}");
            event.setLastError(null);
            outboxRepository.save(event);
        } catch (Exception exception) {
            event.setAttemptCount(event.getAttemptCount() + 1);
            event.setLastError(abbreviate(exception.getMessage()));
            int retrySeconds = Math.min(1 << Math.min(event.getAttemptCount(), 8), MAX_RETRY_SECONDS);
            event.setNextAttemptAt(OffsetDateTime.now().plusSeconds(retrySeconds));
            outboxRepository.save(event);
        }
    }

    private String abbreviate(String message) {
        if (message == null) return "Unknown publish error";
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }
}
