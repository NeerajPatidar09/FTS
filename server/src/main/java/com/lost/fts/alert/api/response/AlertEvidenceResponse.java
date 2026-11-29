
package com.lost.fts.alert.api.response;

import java.time.Instant;

import com.lost.fts.alert.infrastructure.persistence.EvidenceType;

public record AlertEvidenceResponse(
        Long id,
        String ruleHitRef,
        EvidenceType evidenceType,
        String evidenceRef,
        String summary,
        Instant capturedAt
) {
}
