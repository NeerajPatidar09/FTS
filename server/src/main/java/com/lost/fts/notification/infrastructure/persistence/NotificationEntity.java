package com.lost.fts.notification.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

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
    name = "notifications",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_notifications_notification_ref",
            columnNames = "notification_ref"
        )
    },
    indexes = {
        @Index(
            name = "idx_notification_recipient_created",
            columnList = "recipient_user_id, created_at"
        ),
        @Index(
            name = "idx_notification_status_created",
            columnList = "status, created_at"
        ),
        @Index(
            name = "idx_notification_channel_status",
            columnList = "channel, status"
        )
    }
)
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "notification_ref",
        nullable = false,
        updatable = false,
        length = 36
    )
    private String notificationRef;

    /*
     * References the User ID from the security module.
     * Kept as a scalar ID to avoid coupling notification
     * persistence to the security entity.
     *
     * Null is allowed for external recipients.
     */
    @Column(name = "recipient_user_id")
    private Long recipientUserId;

    /*
     * Snapshot of the delivery destination.
     * Examples: email address, phone number, device token.
     */
    @Column(name = "recipient_address", length = 320)
    private String recipientAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private NotificationChannel channel;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "template_code", length = 100)
    private String templateCode;

    @Column(name = "subject", length = 255)
    private String subject;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "failure_code", length = 100)
    private String failureCode;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private Long rowVersion;

    protected NotificationEntity() {
    }

    public NotificationEntity(
        Long recipientUserId,
        String recipientAddress,
        NotificationChannel channel,
        String eventType,
        String templateCode,
        String subject,
        String message,
        int maxAttempts
    ) {
        if (recipientUserId == null && isBlank(recipientAddress)) {
            throw new IllegalArgumentException(
                "A recipient user ID or recipient address is required"
            );
        }

        if (channel == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }

        if (isBlank(eventType)) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (isBlank(message)) {
            throw new IllegalArgumentException("Notification message is required");
        }

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Max attempts must be at least 1");
        }

        if (channel != NotificationChannel.IN_APP
                && isBlank(recipientAddress)) {
            throw new IllegalArgumentException(
                "Recipient address is required for external delivery channels"
            );
        }

        this.notificationRef = UUID.randomUUID().toString();
        this.recipientUserId = recipientUserId;
        this.recipientAddress = recipientAddress;
        this.channel = channel;
        this.eventType = eventType.trim();
        this.templateCode = templateCode;
        this.subject = subject;
        this.message = message;
        this.status = NotificationStatus.PENDING;
        this.attemptCount = 0;
        this.maxAttempts = maxAttempts;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (this.notificationRef == null) {
            this.notificationRef = UUID.randomUUID().toString();
        }

        if (this.status == null) {
            this.status = NotificationStatus.PENDING;
        }

        if (this.createdAt == null) {
            this.createdAt = now;
        }

        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void markProcessing() {
        if (this.status != NotificationStatus.PENDING
                && this.status != NotificationStatus.FAILED) {
            throw new IllegalStateException(
                "Only pending or failed notifications can be processed"
            );
        }

        if (this.attemptCount >= this.maxAttempts) {
            throw new IllegalStateException(
                "Maximum notification attempts reached"
            );
        }

        this.status = NotificationStatus.PROCESSING;
        this.attemptCount++;
        this.nextAttemptAt = null;
        this.failureCode = null;
        this.failureReason = null;
    }

    public void markSent(Instant sentAt) {
        if (this.status != NotificationStatus.PROCESSING) {
            throw new IllegalStateException(
                "Only processing notifications can be marked as sent"
            );
        }

        if (sentAt == null) {
            throw new IllegalArgumentException("Sent time is required");
        }

        this.status = NotificationStatus.SENT;
        this.sentAt = sentAt;
        this.nextAttemptAt = null;
        this.failureCode = null;
        this.failureReason = null;
    }

    public void markFailed(
        String failureCode,
        String failureReason,
        Instant nextAttemptAt
    ) {
        if (this.status != NotificationStatus.PROCESSING) {
            throw new IllegalStateException(
                "Only processing notifications can be marked as failed"
            );
        }

        if (isBlank(failureCode)) {
            throw new IllegalArgumentException("Failure code is required");
        }

        this.status = NotificationStatus.FAILED;
        this.failureCode = failureCode.trim();
        this.failureReason = failureReason;
        this.nextAttemptAt =
            this.attemptCount < this.maxAttempts ? nextAttemptAt : null;
    }

    public void markRead(Instant readAt) {
        if (this.channel != NotificationChannel.IN_APP) {
            throw new IllegalStateException(
                "Only in-app notifications can be marked as read"
            );
        }

        if (this.status != NotificationStatus.SENT) {
            throw new IllegalStateException(
                "Only sent notifications can be marked as read"
            );
        }

        if (readAt == null) {
            throw new IllegalArgumentException("Read time is required");
        }

        if (this.readAt == null) {
            this.readAt = readAt;
        }
    }

    public void cancel() {
        if (this.status == NotificationStatus.SENT
                || this.status == NotificationStatus.CANCELLED) {
            throw new IllegalStateException(
                "This notification cannot be cancelled"
            );
        }

        this.status = NotificationStatus.CANCELLED;
        this.nextAttemptAt = null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public Long getId() {
        return id;
    }

    public String getNotificationRef() {
        return notificationRef;
    }

    public Long getRecipientUserId() {
        return recipientUserId;
    }

    public String getRecipientAddress() {
        return recipientAddress;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public String getEventType() {
        return eventType;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public String getFailureCode() {
        return failureCode;
    }

    public String getFailureReason() {
        return failureReason;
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