package com.lost.fts.notification.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.lost.fts.notification.infrastructure.persistence.NotificationChannel;

public record CreateNotificationTemplateRequest(

        @NotBlank(message = "Template code is required") @Size(max = 100) String templateCode,

        @NotBlank(message = "Template name is required") @Size(max = 150) String name,

        @Size(max = 500) String description,

        @NotBlank(message = "Event type is required") @Size(max = 100) String eventType,

        @NotNull(message = "Notification channel is required") NotificationChannel channel,

        @Size(max = 500) String subjectTemplate,

        @NotBlank(message = "Template body is required") String bodyTemplate

) {
}
