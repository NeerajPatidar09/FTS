package com.lost.fts.alert.application.event;

import java.time.Instant;

import com.lost.fts.alert.infrastructure.persistence.AlertStatus;

public record AlertEscalatedEvent(
        String alertRef,
        AlertStatus previousStatus,
        AlertStatus newStatus,
        int escalationLevel,
        String reason,
        String escalatedBy,
        Instant escalatedAt
) {
}