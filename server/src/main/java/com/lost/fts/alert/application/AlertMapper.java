package com.lost.fts.alert.application;

import java.util.List;
import org.springframework.stereotype.Component;
import com.lost.fts.alert.api.response.AlertEvidenceResponse;
import com.lost.fts.alert.api.response.AlertResponse;
import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEvidenceEntity;

@Component
public class AlertMapper {

        public AlertResponse toResponse(
                        AlertEntity alert,
                        List<AlertEvidenceEntity> evidence) {

                List<AlertEvidenceResponse> evidenceResponses = evidence.stream()
                                .map(this::toEvidenceResponse)
                                .toList();

                return new AlertResponse(
                                alert.getId(),
                                alert.getAlertRef(),
                                alert.getRiskAssessment().getAssessmentRef(),
                                alert.getCorrelationKey(),
                                alert.getDomain(),
                                alert.getSeverity(),
                                alert.getStatus(),
                                alert.getTitle(),
                                alert.getDescription(),
                                alert.getAssignedTo(),
                                alert.getAcknowledgedBy(),
                                alert.getAcknowledgedAt(),
                                alert.getSlaDueAt(),
                                alert.getResolvedBy(),
                                alert.getResolutionCode(),
                                alert.getResolvedAt(),
                                alert.getCreatedBy(),
                                alert.getCreatedAt(),
                                alert.getUpdatedAt(),
                                alert.getSlaBreachedAt(),
                                alert.getRowVersion(),
                                evidenceResponses);
        }

        private AlertEvidenceResponse toEvidenceResponse(
                        AlertEvidenceEntity evidence) {

                return new AlertEvidenceResponse(
                                evidence.getId(),
                                evidence.getRuleHit() == null
                                                ? null
                                                : evidence.getRuleHit().getRuleHitRef(),
                                evidence.getEvidenceType(),
                                evidence.getEvidenceRef(),
                                evidence.getSummary(),
                                evidence.getCapturedAt());
        }
}
