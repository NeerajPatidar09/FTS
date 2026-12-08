package com.lost.fts.notification.infrastructure.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(
    name = "notification_templates",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_notification_template_code_channel",
            columnNames = {"template_code", "channel"}
        )
    },
    indexes = {
        @Index(
            name = "idx_notification_template_status",
            columnList = "status"
        ),
        @Index(
            name = "idx_notification_template_event",
            columnList = "event_type"
        )
    }
)
public class NotificationTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "template_code",
        nullable = false,
        length = 100
    )
    private String templateCode;

    @Column(
        name = "name",
        nullable = false,
        length = 150
    )
    private String name;

    @Column(
        name = "description",
        length = 500
    )
    private String description;

    @Column(
        name = "event_type",
        nullable = false,
        length = 100
    )
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "channel",
        nullable = false,
        length = 20
    )
    private NotificationChannel channel;

    @Column(
        name = "subject_template",
        length = 500
    )
    private String subjectTemplate;

    @Column(
        name = "body_template",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String bodyTemplate;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        nullable = false,
        length = 20
    )
    private NotificationTemplateStatus status;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(
        name = "updated_at",
        nullable = false
    )
    private Instant updatedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private Long rowVersion;

    protected NotificationTemplateEntity() {
    }

    public NotificationTemplateEntity(
        String templateCode,
        String name,
        String description,
        String eventType,
        NotificationChannel channel,
        String subjectTemplate,
        String bodyTemplate,
        Long createdBy
    ) {
        if (isBlank(templateCode)) {
            throw new IllegalArgumentException(
                "Template code is required"
            );
        }

        if (isBlank(name)) {
            throw new IllegalArgumentException(
                "Template name is required"
            );
        }

        if (isBlank(eventType)) {
            throw new IllegalArgumentException(
                "Event type is required"
            );
        }

        if (channel == null) {
            throw new IllegalArgumentException(
                "Notification channel is required"
            );
        }

        validateContent(channel, subjectTemplate, bodyTemplate);

        this.templateCode = templateCode.trim().toUpperCase();
        this.name = name.trim();
        this.description = description;
        this.eventType = eventType.trim().toUpperCase();
        this.channel = channel;
        this.subjectTemplate = subjectTemplate;
        this.bodyTemplate = bodyTemplate;
        this.status = NotificationTemplateStatus.DRAFT;
        this.createdBy = createdBy;
    }

    public void updateContent(
        String name,
        String description,
        String subjectTemplate,
        String bodyTemplate,
        Long updatedBy
    ) {
        if (this.status == NotificationTemplateStatus.INACTIVE) {
            throw new IllegalStateException(
                "Inactive templates cannot be updated"
            );
        }

        if (isBlank(name)) {
            throw new IllegalArgumentException(
                "Template name is required"
            );
        }

        validateContent(
            this.channel,
            subjectTemplate,
            bodyTemplate
        );

        this.name = name.trim();
        this.description = description;
        this.subjectTemplate = subjectTemplate;
        this.bodyTemplate = bodyTemplate;
        this.updatedBy = updatedBy;
    }

    public void activate(Long updatedBy) {
        if (this.status == NotificationTemplateStatus.ACTIVE) {
            throw new IllegalStateException(
                "Template is already active"
            );
        }

        validateContent(
            this.channel,
            this.subjectTemplate,
            this.bodyTemplate
        );

        this.status = NotificationTemplateStatus.ACTIVE;
        this.updatedBy = updatedBy;
    }

    public void deactivate(Long updatedBy) {
        if (this.status != NotificationTemplateStatus.ACTIVE) {
            throw new IllegalStateException(
                "Only active templates can be deactivated"
            );
        }

        this.status = NotificationTemplateStatus.INACTIVE;
        this.updatedBy = updatedBy;
    }

    private static void validateContent(
        NotificationChannel channel,
        String subjectTemplate,
        String bodyTemplate
    ) {
        if (isBlank(bodyTemplate)) {
            throw new IllegalArgumentException(
                "Template body is required"
            );
        }

        if (channel == NotificationChannel.EMAIL
                && isBlank(subjectTemplate)) {
            throw new IllegalArgumentException(
                "Email subject template is required"
            );
        }
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (this.status == null) {
            this.status = NotificationTemplateStatus.DRAFT;
        }

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public Long getId() {
        return id;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getEventType() {
        return eventType;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public String getBodyTemplate() {
        return bodyTemplate;
    }

    public NotificationTemplateStatus getStatus() {
        return status;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getRowVersion() {
        return rowVersion;
    }
}