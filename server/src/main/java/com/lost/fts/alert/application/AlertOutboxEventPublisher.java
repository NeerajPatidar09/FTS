package com.lost.fts.alert.application;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventEntity;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventRepository;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class AlertOutboxEventPublisher {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final String alertTopic;

    public AlertOutboxEventPublisher(
            OutboxEventRepository outboxRepository,
            ObjectMapper objectMapper,
            @Value("${app.messaging.kafka.topics.alert-events:alert-events}")
            String alertTopic) {

        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.alertTopic = alertTopic;
    }

    public void publishCreated(AlertEntity alert) {

        String eventId = "ALERT_CREATED:" + alert.getAlertRef();

        ObjectNode payload = createBasePayload(alert, "ALERT_CREATED");

        saveEvent(eventId, "ALERT_CREATED", alert, payload);
    }

    public void publishEscalated(
            AlertEntity alert,
            String reason,
            int escalationLevel,
            String escalatedBy,
            Instant escalatedAt) {

        String eventId = "ALERT_ESCALATED:"
                + alert.getAlertRef()
                + ":"
                + escalationLevel;

        ObjectNode payload = createBasePayload(
                alert,
                "ALERT_ESCALATED"
        );

        payload.put("reason", reason);
        payload.put("escalationLevel", escalationLevel);
        payload.put("escalatedBy", escalatedBy);
        payload.put("escalatedAt", escalatedAt.toString());

        saveEvent(eventId, "ALERT_ESCALATED", alert, payload);
    }

    private ObjectNode createBasePayload(
            AlertEntity alert,
            String eventType) {

        ObjectNode payload = objectMapper.createObjectNode();

        payload.put("eventType", eventType);
        payload.put("alertRef", alert.getAlertRef());
        payload.put(
                "assessmentRef",
                alert.getRiskAssessment().getAssessmentRef()
        );
        payload.put("domain", alert.getDomain().name());
        payload.put("severity", alert.getSeverity().name());
        payload.put("status", alert.getStatus().name());
        payload.put("title", alert.getTitle());
        payload.put("description", alert.getDescription());
        payload.put("createdAt", alert.getCreatedAt().toString());

        if (alert.getSlaDueAt() != null) {
            payload.put("slaDueAt", alert.getSlaDueAt().toString());
        }

        if (alert.getSlaBreachedAt() != null) {
            payload.put(
                    "slaBreachedAt",
                    alert.getSlaBreachedAt().toString()
            );
        }

        return payload;
    }

    private void saveEvent(
            String eventId,
            String eventType,
            AlertEntity alert,
            ObjectNode payload) {

        if (outboxRepository.existsByEventId(eventId)) {
            return;
        }

        OutboxEventEntity event = new OutboxEventEntity(
                eventId,
                alertTopic,
                "ALERT",
                alert.getAlertRef(),
                eventType,
                payload,
                Instant.now()
        );

        outboxRepository.save(event);
    }
}