package com.lost.fts.notification.api.mapper;

import org.springframework.stereotype.Component;

import com.lost.fts.notification.api.response.NotificationTemplateResponse;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateEntity;

@Component
public class NotificationTemplateMapper {

    public NotificationTemplateResponse toResponse(
            NotificationTemplateEntity entity) {
        return new NotificationTemplateResponse(
                entity.getId(),
                entity.getTemplateCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getEventType(),
                entity.getChannel(),
                entity.getSubjectTemplate(),
                entity.getBodyTemplate(),
                entity.getStatus(),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getRowVersion());
    }
}