package com.lost.fts.alert.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.alert.application.notification.AlertNotificationHandler;
import com.lost.fts.messaging.infrastructure.persistence.ProcessedEventEntity;
import com.lost.fts.messaging.infrastructure.persistence.ProcessedEventRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class AlertNotificationConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final AlertNotificationHandler notificationHandler;
    private final ObjectMapper objectMapper;
    private final String consumerName;

    public AlertNotificationConsumer(
            ProcessedEventRepository processedEventRepository,
            AlertNotificationHandler notificationHandler,
            ObjectMapper objectMapper,
            @Value("${app.messaging.kafka.consumer-name:ALERT_NOTIFICATION_CONSUMER}")
            String consumerName) {

        this.processedEventRepository = processedEventRepository;
        this.notificationHandler = notificationHandler;
        this.objectMapper = objectMapper;
        this.consumerName = consumerName;
    }

    @KafkaListener(
            topics = "${app.messaging.kafka.topics.alert-events:alert-events}",
            groupId = "${spring.kafka.consumer.group-id:fts-alert-notifications}"
    )
    @Transactional
    public void consume(ConsumerRecord<String, String> record)
            throws Exception {

        String eventId = record.key();
        String message = record.value();

        if (eventId == null || eventId.isBlank()
                || message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Alert event ID and payload are required"
            );
        }

        JsonNode payload = objectMapper.readTree(message);

        String eventType = payload.path("eventType").asText();

        if (eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "Alert event type is required"
            );
        }

        String payloadHash = sha256(message);

        var existing = processedEventRepository
                .findByConsumerNameAndEventId(consumerName, eventId);

        if (existing.isPresent()) {

            if (!payloadHash.equals(existing.get().getPayloadHash())) {
                throw new IllegalStateException(
                        "Event ID was reused with a different payload"
                );
            }

            // Already processed successfully.
            return;
        }

        // Handler failure rolls back the ProcessedEvent insert.
        notificationHandler.handle(eventType, payload);

        processedEventRepository.save(
                new ProcessedEventEntity(
                        consumerName,
                        eventId,
                        eventType,
                        payloadHash,
                        Instant.now()
                )
        );
    }

    private String sha256(String value) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                value.getBytes(StandardCharsets.UTF_8)
        );

        return HexFormat.of().formatHex(hash);
    }
}