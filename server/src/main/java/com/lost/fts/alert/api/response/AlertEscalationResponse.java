package com.lost.fts.alert.api.response;

import java.time.Instant;

import com.lost.fts.alert.infrastructure.persistence.AlertStatus;

public record AlertEscalationResponse(
        Long id,
        String alertRef,
        AlertStatus previousStatus,
        AlertStatus newStatus,
        int escalationLevel,
        String reason,
        String escalatedBy,
        Instant escalatedAt
) {
}