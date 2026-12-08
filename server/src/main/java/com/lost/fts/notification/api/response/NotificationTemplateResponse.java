package com.lost.fts.notification.api.response;

import java.time.Instant;
import com.lost.fts.notification.infrastructure.persistence.NotificationChannel;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateStatus;

public record NotificationTemplateResponse(
        Long id,
        String templateCode,
        String name,
        String description,
        String eventType,
        NotificationChannel channel,
        String subjectTemplate,
        String bodyTemplate,
        NotificationTemplateStatus status,
        Long createdBy,
        Long updatedBy,
        Instant createdAt,
        Instant updatedAt,
        Long rowVersion) {
}
