package com.lost.fts.notification.application;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lost.fts.notification.api.mapper.NotificationTemplateMapper;
import com.lost.fts.notification.api.request.CreateNotificationTemplateRequest;
import com.lost.fts.notification.api.request.UpdateNotificationTemplateRequest;
import com.lost.fts.notification.api.response.NotificationTemplateResponse;
import com.lost.fts.notification.infrastructure.persistence.NotificationChannel;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateEntity;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateRepository;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateStatus;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class NotificationTemplateServiceImpl
        implements NotificationTemplateService {

    private final NotificationTemplateRepository templateRepository;
    private final NotificationTemplateMapper templateMapper;

    public NotificationTemplateServiceImpl(
            NotificationTemplateRepository templateRepository,
            NotificationTemplateMapper templateMapper) {
        this.templateRepository = templateRepository;
        this.templateMapper = templateMapper;
    }

    @Override
    public NotificationTemplateResponse createTemplate(CreateNotificationTemplateRequest request,Long createdBy) {
        validateRequest(request);
        String templateCode = request.templateCode().trim().toUpperCase();
        boolean exists = templateRepository.existsByTemplateCodeAndChannel(templateCode,request.channel());

        if (exists) {
            throw new IllegalArgumentException("Template already exists for code: "+ templateCode+ " and channel: "+ request.channel());
        }

        NotificationTemplateEntity entity = new NotificationTemplateEntity(
                templateCode,
                request.name(),
                request.description(),
                request.eventType(),
                request.channel(),
                request.subjectTemplate(),
                request.bodyTemplate(),
                createdBy);

        NotificationTemplateEntity saved = templateRepository.save(entity);
        return templateMapper.toResponse(saved);
    }

    @Override
    public NotificationTemplateResponse updateTemplate(Long id,UpdateNotificationTemplateRequest request,Long updatedBy) {
        NotificationTemplateEntity entity = findEntityById(id);

        entity.updateContent(request.name(),request.description(),request.subjectTemplate(),request.bodyTemplate(),updatedBy);
        return templateMapper.toResponse(templateRepository.save(entity));
    }

    @Override
    public NotificationTemplateResponse activateTemplate(Long id,Long updatedBy) {
        NotificationTemplateEntity entity = findEntityById(id);
        entity.activate(updatedBy);

        return templateMapper.toResponse(templateRepository.save(entity));
    }

    @Override
    public NotificationTemplateResponse deactivateTemplate(Long id,Long updatedBy) {
        NotificationTemplateEntity entity = findEntityById(id);
        entity.deactivate(updatedBy);

        return templateMapper.toResponse(templateRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateResponse getTemplateById(Long id) {
        return templateMapper.toResponse(findEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateResponse getTemplateByCode(String templateCode,NotificationChannel channel) {
        if (templateCode == null || templateCode.isBlank()) {
            throw new IllegalArgumentException("Template code is required");
        }

        if (channel == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }

        NotificationTemplateEntity entity = templateRepository.findByTemplateCodeAndChannel(templateCode.trim().toUpperCase(),channel)
                .orElseThrow(() -> new EntityNotFoundException("Notification template not found"));

        return templateMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateResponse> getTemplatesByStatus(NotificationTemplateStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Template status is required");
        }

        return templateRepository.findByStatusOrderByCreatedAtDesc(status).stream().map(templateMapper::toResponse).toList();
    }

    private NotificationTemplateEntity findEntityById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Valid template ID is required");
        }

        return templateRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Notification template not found with ID: " + id));
    }

    private void validateRequest(CreateNotificationTemplateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Template request is required");
        }
        if (request.channel() == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }
    }
}
