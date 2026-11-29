package com.lost.fts.alert.infrastructure.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "alert_escalation_history",
    indexes = {
        @Index(name = "idx_alert_escalation_alert", columnList = "alert_id"),
        @Index(name = "idx_alert_escalation_time", columnList = "escalated_at")
    }
)
public class AlertEscalationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_id", nullable = false)
    private AlertEntity alert;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", nullable = false, length = 40)
    private AlertStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 40)
    private AlertStatus newStatus;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "escalated_by", nullable = false, length = 100)
    private String escalatedBy;

    @Column(name = "escalated_at", nullable = false)
    private Instant escalatedAt;

    protected AlertEscalationEntity() {
    }

    public AlertEscalationEntity(
            AlertEntity alert,
            AlertStatus previousStatus,
            AlertStatus newStatus,
            int escalationLevel,
            String reason,
            String escalatedBy,
            Instant escalatedAt) {

        if (alert == null || previousStatus == null || newStatus == null) {
            throw new IllegalArgumentException(
                    "Alert and escalation statuses are required"
            );
        }

        if (escalationLevel < 1) {
            throw new IllegalArgumentException(
                    "Escalation level must be at least 1"
            );
        }

        if (reason == null || reason.isBlank() || reason.length() > 500) {
            throw new IllegalArgumentException("Valid reason is required");
        }

        if (escalatedBy == null || escalatedBy.isBlank()
                || escalatedBy.length() > 100) {
            throw new IllegalArgumentException("Valid actor is required");
        }

        if (escalatedAt == null) {
            throw new IllegalArgumentException("Escalation time is required");
        }

        this.alert = alert;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.escalationLevel = escalationLevel;
        this.reason = reason;
        this.escalatedBy = escalatedBy;
        this.escalatedAt = escalatedAt;
    }

    public Long getId() {
        return id;
    }

    public AlertEntity getAlert() {
        return alert;
    }

    public AlertStatus getPreviousStatus() {
        return previousStatus;
    }

    public AlertStatus getNewStatus() {
        return newStatus;
    }

    public int getEscalationLevel() {
        return escalationLevel;
    }

    public String getReason() {
        return reason;
    }

    public String getEscalatedBy() {
        return escalatedBy;
    }

    public Instant getEscalatedAt() {
        return escalatedAt;
    }
}