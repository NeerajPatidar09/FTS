package com.lost.fts.notification.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateNotificationTemplateRequest(

        @NotBlank(message = "Template name is required") @Size(max = 150) String name,

        @Size(max = 500) String description,

        @Size(max = 500) String subjectTemplate,

        @NotBlank(message = "Template body is required") String bodyTemplate

) {
}
