package com.lost.fts.notification.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.lost.fts.notification.api.request.CreateNotificationTemplateRequest;
import com.lost.fts.notification.api.request.UpdateNotificationTemplateRequest;
import com.lost.fts.notification.api.response.NotificationTemplateResponse;
import com.lost.fts.notification.application.NotificationTemplateService;
import com.lost.fts.notification.infrastructure.persistence.NotificationChannel;
import com.lost.fts.notification.infrastructure.persistence.NotificationTemplateStatus;

@RestController
@RequestMapping("/api/v1/notification-templates")
// @Tag(
//     name = "Notification Template Management",
//     description = "APIs for managing notification templates"
// )
public class NotificationTemplateController {

    private final NotificationTemplateService templateService;

    public NotificationTemplateController(
        NotificationTemplateService templateService
    ) {
        this.templateService = templateService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_CREATE')")
    // @Operation(summary = "Create a notification template")
    public ResponseEntity<NotificationTemplateResponse> createTemplate(
        @Valid @RequestBody CreateNotificationTemplateRequest request,
        @AuthenticationPrincipal(expression = "user.id") Long actorId
    ) {
        NotificationTemplateResponse response =
            templateService.createTemplate(request, actorId);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_VIEW')")
    // @Operation(summary = "Get notification templates by status")
    public ResponseEntity<List<NotificationTemplateResponse>> getTemplates(
        @RequestParam NotificationTemplateStatus status
    ) {
        return ResponseEntity.ok(
            templateService.getTemplatesByStatus(status)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_VIEW')")
    // @Operation(summary = "Get a notification template by ID")
    public ResponseEntity<NotificationTemplateResponse> getTemplateById(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(
            templateService.getTemplateById(id)
        );
    }

    @GetMapping("/by-code")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_VIEW')")
    // @Operation(summary = "Get a template by code and channel")
    public ResponseEntity<NotificationTemplateResponse> getTemplateByCode(
        @RequestParam String templateCode,
        @RequestParam NotificationChannel channel
    ) {
        return ResponseEntity.ok(
            templateService.getTemplateByCode(templateCode, channel)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_UPDATE')")
    // @Operation(summary = "Update a notification template")
    public ResponseEntity<NotificationTemplateResponse> updateTemplate(
        @PathVariable Long id,
        @Valid @RequestBody UpdateNotificationTemplateRequest request,
        @AuthenticationPrincipal(expression = "user.id") Long actorId
    ) {
        return ResponseEntity.ok(
            templateService.updateTemplate(id, request, actorId)
        );
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_ACTIVATE')")
    // @Operation(summary = "Activate a notification template")
    public ResponseEntity<NotificationTemplateResponse> activateTemplate(
        @PathVariable Long id,
        @AuthenticationPrincipal(expression = "user.id") Long actorId
    ) {
        return ResponseEntity.ok(
            templateService.activateTemplate(id, actorId)
        );
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_DEACTIVATE')")
    // @Operation(summary = "Deactivate a notification template")
    public ResponseEntity<NotificationTemplateResponse> deactivateTemplate(
        @PathVariable Long id,
        @AuthenticationPrincipal(expression = "user.id") Long actorId
    ) {
        return ResponseEntity.ok(
            templateService.deactivateTemplate(id, actorId)
        );
    }
}

