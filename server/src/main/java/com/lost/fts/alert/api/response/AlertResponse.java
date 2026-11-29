
package com.lost.fts.alert.api.response;

import java.time.Instant;
import java.util.List;

import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

public record AlertResponse(
        Long id,
        String alertRef,
        String assessmentRef,
        String correlationKey,
        RuleDomain domain,
        AlertSeverity severity,
        AlertStatus status,
        String title,
        String description,
        String assignedTo,
        String acknowledgedBy,
        Instant acknowledgedAt,
        Instant slaDueAt,
        String resolvedBy,
        String resolutionCode,
        Instant resolvedAt,
        String createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant slaBreachedAt,
        Long rowVersion,
        List<AlertEvidenceResponse> evidence
) {
    public AlertResponse {
        evidence = evidence == null ? List.of() : List.copyOf(evidence);
    }
}
