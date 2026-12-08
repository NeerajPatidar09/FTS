package com.lost.fts.notification.application;

import java.util.List;

import com.lost.fts.notification.api.request.CreateNotificationTemplateRequest;
import com.lost.fts.notification.api.request.UpdateNotificationTemplateRequest;
import com.lost.fts.notification.api.response.NotificationTemplateResponse;
import com.lost.fts.notification.infrastructure.persistence.NotificationChannel;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateStatus;

public interface NotificationTemplateService {
    NotificationTemplateResponse createTemplate(CreateNotificationTemplateRequest request,Long createdBy);
    NotificationTemplateResponse updateTemplate(Long id,UpdateNotificationTemplateRequest request,Long updatedBy);
    NotificationTemplateResponse activateTemplate(Long id,Long updatedBy);
    NotificationTemplateResponse deactivateTemplate(Long id,Long updatedBy);
    NotificationTemplateResponse getTemplateById(Long id);
    NotificationTemplateResponse getTemplateByCode(String templateCode,NotificationChannel channel);
    List<NotificationTemplateResponse> getTemplatesByStatus(NotificationTemplateStatus status);
}
