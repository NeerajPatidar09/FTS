package com.lost.fts.alert.application;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEvidenceEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEvidenceRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.EvidenceType;
import com.lost.fts.detection.infrastructure.persistence.RuleHitEntity;
import com.lost.fts.detection.infrastructure.persistence.RuleHitRepository;
import com.lost.fts.riskassessment.infrastructure.persistence.AssessmentOutcome;
import com.lost.fts.riskassessment.infrastructure.persistence.AssessmentStatus;
import com.lost.fts.riskassessment.infrastructure.persistence.RiskAssessmentEntity;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

@Service
public class AlertGenerationServiceImpl implements AlertGenerationService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final AlertService alertService;
    private final AlertEvidenceRepository alertEvidenceRepository;
    private final RuleHitRepository ruleHitRepository;

    private final Map<AlertSeverity, Duration> slaDurations;

    public AlertGenerationServiceImpl(
            AlertService alertService,
            AlertRepository alertRepository,
            AlertEvidenceRepository alertEvidenceRepository,
            RuleHitRepository ruleHitRepository,
            @Value("${ews.alert.sla-hours.critical:1}") long criticalHours,
            @Value("${ews.alert.sla-hours.high:4}") long highHours,
            @Value("${ews.alert.sla-hours.medium:12}") long mediumHours,
            @Value("${ews.alert.sla-hours.low:24}") long lowHours) {

        this.alertService = alertService;
        this.alertEvidenceRepository = alertEvidenceRepository;
        this.ruleHitRepository = ruleHitRepository;

        this.slaDurations = Map.of(
                AlertSeverity.CRITICAL, Duration.ofHours(criticalHours),
                AlertSeverity.HIGH, Duration.ofHours(highHours),
                AlertSeverity.MEDIUM, Duration.ofHours(mediumHours),
                AlertSeverity.LOW, Duration.ofHours(lowHours)
        );

        validateSlaConfiguration();
    }

    @Override
    @Transactional
    public List<AlertEntity> generateForAssessment(
            RiskAssessmentEntity assessment) {

        if (assessment == null) {
            throw new IllegalArgumentException(
                    "Risk assessment is required"
            );
        }

        if (assessment.getStatus() != AssessmentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Only completed assessments can generate alerts"
            );
        }

        if (assessment.getOutcome() != AssessmentOutcome.ALERTRECOMMENDED) {
            return List.of();
        }

        if (assessment.getId() == null) {
            throw new IllegalStateException(
                    "Assessment must be persisted before alert generation"
            );
        }

        List<RuleHitEntity> ruleHits =
                ruleHitRepository.findByRiskAssessmentId(
                        assessment.getId()
                );

        if (ruleHits.isEmpty()) {
            return List.of();
        }

        Map<RuleDomain, List<RuleHitEntity>> hitsByDomain =
                groupByDomain(ruleHits);

        List<AlertEntity> generatedAlerts = new ArrayList<>();

        for (Map.Entry<RuleDomain, List<RuleHitEntity>> entry
                : hitsByDomain.entrySet()) {

            RuleDomain domain = entry.getKey();
            List<RuleHitEntity> domainHits = entry.getValue();

            AlertSeverity severity = determineSeverity(domainHits);

            String correlationKey = buildCorrelationKey(
                    assessment,
                    domain
            );

            String deduplicationKey = buildDeduplicationKey(
                    assessment,
                    domain
            );

            String title = buildTitle(domain, severity);

            String description = buildDescription(
                    assessment,
                    domainHits
            );

            Instant now = Instant.now();

            Instant slaDueAt = now.plus(
                    slaDurations.get(severity)
            );

            AlertEntity alert = alertService.createAlert(
                    assessment,
                    correlationKey,
                    deduplicationKey,
                    domain,
                    severity,
                    title,
                    description,
                    SYSTEM_ACTOR,
                    slaDueAt
            );

            persistEvidence(alert, domainHits);

            generatedAlerts.add(alert);
        }

        return List.copyOf(generatedAlerts);
    }

    private Map<RuleDomain, List<RuleHitEntity>> groupByDomain(
            List<RuleHitEntity> ruleHits) {

        Map<RuleDomain, List<RuleHitEntity>> grouped = new HashMap<>();

        for (RuleHitEntity ruleHit : ruleHits) {

            RuleDomain domain = ruleHit.getRuleVersion()
                    .getRule()
                    .getDomain();

            if (domain == null) {
                throw new IllegalStateException(
                        "Rule domain is missing for rule hit: "
                                + ruleHit.getRuleHitRef()
                );
            }

            grouped.computeIfAbsent(
                    domain,
                    ignored -> new ArrayList<>()
            ).add(ruleHit);
        }

        return grouped;
    }

    private AlertSeverity determineSeverity(
            List<RuleHitEntity> ruleHits) {

        return ruleHits.stream()
                .map(hit -> AlertSeverity.valueOf(
                        hit.getSeveritySnapshot().name()
                ))
                .max((first, second) ->
                        Integer.compare(
                                severityRank(first),
                                severityRank(second)
                        ))
                .orElse(AlertSeverity.LOW);
    }

    private int severityRank(AlertSeverity severity) {

        return switch (severity) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }

    private String buildCorrelationKey(
            RiskAssessmentEntity assessment,
            RuleDomain domain) {

        return "RISK_ASSESSMENT:"
                + assessment.getAssessmentRef()
                + ":"
                + domain.name();
    }

    private String buildDeduplicationKey(
            RiskAssessmentEntity assessment,
            RuleDomain domain) {

        return "RA:"
                + assessment.getAssessmentRef()
                + ":"
                + domain.name();
    }

    private String buildTitle(
            RuleDomain domain,
            AlertSeverity severity) {

        return severity.name()
                + " "
                + domain.name()
                + " RISK DETECTED";
    }

    private String buildDescription(
            RiskAssessmentEntity assessment,
            List<RuleHitEntity> ruleHits) {

        String ruleCodes = ruleHits.stream()
                .map(RuleHitEntity::getRuleCodeSnapshot)
                .distinct()
                .sorted()
                .reduce((first, second) -> first + ", " + second)
                .orElse("N/A");

        return "Automated risk assessment detected "
                + ruleHits.size()
                + " matching rule hit(s). "
                + "Assessment reference: "
                + assessment.getAssessmentRef()
                + ". Risk score: "
                + assessment.getRiskScore()
                + ". Matched rules: "
                + ruleCodes;
    }

    private void persistEvidence(
            AlertEntity alert,
            List<RuleHitEntity> ruleHits) {

        List<AlertEvidenceEntity> existingEvidence =
                alertEvidenceRepository.findByAlertId(alert.getId());

        Set<Long> existingRuleHitIds = new HashSet<>();

        for (AlertEvidenceEntity evidence : existingEvidence) {
            if (evidence.getRuleHit() != null
                    && evidence.getRuleHit().getId() != null) {

                existingRuleHitIds.add(
                        evidence.getRuleHit().getId()
                );
            }
        }

        List<AlertEvidenceEntity> newEvidence = new ArrayList<>();

        for (RuleHitEntity ruleHit : ruleHits) {

            if (existingRuleHitIds.contains(ruleHit.getId())) {
                continue;
            }

            AlertEvidenceEntity evidence = new AlertEvidenceEntity(
                    alert,
                    ruleHit,
                    EvidenceType.RULEHIT,
                    ruleHit.getRuleHitRef(),
                    ruleHit.getReason(),
                    ruleHit.getEvidence(),
                    ruleHit.getTriggeredAt()
            );

            newEvidence.add(evidence);
        }

        if (!newEvidence.isEmpty()) {
            alertEvidenceRepository.saveAll(newEvidence);
        }
    }

    private void validateSlaConfiguration() {

        for (Map.Entry<AlertSeverity, Duration> entry
                : slaDurations.entrySet()) {

            if (entry.getValue().isNegative()
                    || entry.getValue().isZero()) {

                throw new IllegalArgumentException(
                        "SLA duration must be positive for severity "
                                + entry.getKey()
                );
            }
        }
    }
}
