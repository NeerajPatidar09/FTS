// package com.lost.fts.riskassessment.application;

// import java.math.BigDecimal;
// import java.util.List;

// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import com.lost.fts.detection.application.DetectionService;
// import com.lost.fts.detection.application.RuleEvaluationContext;
// import com.lost.fts.detection.application.RuleEvaluationResult;

// @Service
// public class RiskAssessmentServiceImpl implements RiskAssessmentService {

//     private final DetectionService detectionService;
//     private final RiskScoreCalculator scoreCalculator;
//     private final BigDecimal alertThreshold;

//     public RiskAssessmentServiceImpl(DetectionService detectionService, RiskScoreCalculator scoreCalculator,
//             @Value("${ews.risk.alert-threshold:70}") BigDecimal alertThreshold) {
//         this.detectionService = detectionService;
//         this.scoreCalculator = scoreCalculator;
//         this.alertThreshold = alertThreshold;

//         if (alertThreshold.compareTo(BigDecimal.ZERO) < 0
//                 || alertThreshold.compareTo(new BigDecimal("100")) > 0) {
//             throw new IllegalArgumentException("Alert threshold must be between 0 and 100");
//         }
//     }

//     @Override
//     @Transactional
//     public RiskAssessmentResult assess(RuleEvaluationContext context) {
//         List<RuleEvaluationResult> results = detectionService.evaluate(context);

//         BigDecimal riskScore = scoreCalculator.calculate(results);
//         boolean alertRequired = riskScore.compareTo(alertThreshold) >= 0;
//         String transactionRef = context.transaction().getTransactionRef();
//         return new RiskAssessmentResult(transactionRef, riskScore, alertRequired, results);
//     }
// }


package com.lost.fts.riskassessment.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.detection.application.ActiveRuleVersionResolver;
import com.lost.fts.detection.application.DetectionService;
import com.lost.fts.detection.application.RuleEvaluationContext;
import com.lost.fts.detection.application.RuleEvaluationResult;
import com.lost.fts.detection.infrastructure.persistence.RuleHitEntity;
import com.lost.fts.detection.infrastructure.persistence.RuleHitRepository;
import com.lost.fts.riskassessment.infrastructure.persistence.RiskAssessmentEntity;
import com.lost.fts.riskassessment.infrastructure.persistence.RiskAssessmentRepository;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleVersionEntity;
import com.lost.fts.alert.application.AlertGenerationService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class RiskAssessmentServiceImpl implements RiskAssessmentService {

    private final DetectionService detectionService;
    private final RiskScoreCalculator scoreCalculator;
    private final RiskDecisionPolicy decisionPolicy;
    private final ActiveRuleVersionResolver activeRuleVersionResolver;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final RuleHitRepository ruleHitRepository;
    private final ObjectMapper objectMapper;
    private final String engineVersion;
    private final AlertGenerationService alertGenerationService;

    public RiskAssessmentServiceImpl(
            DetectionService detectionService,
            RiskScoreCalculator scoreCalculator,
            RiskDecisionPolicy decisionPolicy,
            ActiveRuleVersionResolver activeRuleVersionResolver,
            RiskAssessmentRepository riskAssessmentRepository,
            RuleHitRepository ruleHitRepository,
            ObjectMapper objectMapper,
            @Value("${ews.risk.engine-version:1.0}") String engineVersion, AlertGenerationService alertGenerationService) {

        this.detectionService = detectionService;
        this.scoreCalculator = scoreCalculator;
        this.decisionPolicy = decisionPolicy;
        this.activeRuleVersionResolver = activeRuleVersionResolver;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.ruleHitRepository = ruleHitRepository;
        this.objectMapper = objectMapper;
        this.engineVersion = engineVersion;
        this.alertGenerationService = alertGenerationService;
    }

    @Override
    @Transactional(noRollbackFor = RiskAssessmentExecutionException.class)
    public RiskAssessmentResult assess(RuleEvaluationContext context) {

        Instant startedAt = context.evaluationTime();

        var assessment = new RiskAssessmentEntity(
                "RA-" + UUID.randomUUID(),
                context.transaction(),
                null,
                engineVersion,
                startedAt
        );

        riskAssessmentRepository.save(assessment);

        List<RuleEvaluationResult> evaluatedResults;
        List<RuleHitEntity> ruleHits;

        try {
            List<RuleEvaluationResult> rawResults =
                    detectionService.evaluate(context);

            evaluatedResults = new ArrayList<>();
            ruleHits = new ArrayList<>();

            for (RuleEvaluationResult result : rawResults) {

                if (!result.matched()) {
                    evaluatedResults.add(result);
                    continue;
                }

                RuleVersionEntity activeVersion =
                        activeRuleVersionResolver
                                .findActiveVersion(result.ruleCode())
                                .orElseThrow(() -> new IllegalStateException(
                                        "No active approved version found for rule: "
                                                + result.ruleCode()
                                ));

                Integer configuredRiskPoints =
                        activeVersion.getRiskPoints();

                if (configuredRiskPoints == null
                        || configuredRiskPoints < 0
                        || configuredRiskPoints > 100) {
                    throw new IllegalStateException(
                            "Invalid risk points configured for rule: "
                                    + result.ruleCode()
                    );
                }

                // The approved rule version is the source of truth.
                RuleEvaluationResult versionedResult =
                        new RuleEvaluationResult(
                                result.ruleCode(),
                                true,
                                BigDecimal.valueOf(configuredRiskPoints),
                                result.reason(),
                                result.evidence()
                        );

                evaluatedResults.add(versionedResult);

                JsonNode evidence =
                        objectMapper.valueToTree(result.evidence());

                RuleHitEntity ruleHit = new RuleHitEntity(
                        "RH-" + UUID.randomUUID(),
                        assessment,
                        activeVersion,
                        configuredRiskPoints,
                        result.ruleCode(),
                        result.reason(),
                        evidence,
                        context.evaluationTime()
                );

                ruleHits.add(ruleHit);
            }

        } catch (RuntimeException exception) {

            Instant failedAt = Instant.now().isBefore(startedAt)
                    ? startedAt
                    : Instant.now();

            assessment.markFailed(
                    "RULE_EVALUATION_FAILED",
                    failedAt
            );

            riskAssessmentRepository.save(assessment);

            throw new RiskAssessmentExecutionException(
                    "Risk assessment failed for transaction: "
                            + context.transaction().getTransactionRef(),
                    exception
            );
        }

        // Persist hits only after all rules have been evaluated successfully.
        if (!ruleHits.isEmpty()) {
            ruleHitRepository.saveAll(ruleHits);
        }

        BigDecimal calculatedScore =
                scoreCalculator.calculate(evaluatedResults);

        int finalScore = calculatedScore.intValueExact();

        var riskLevel =
                decisionPolicy.determineRiskLevel(finalScore);

        var outcome =
                decisionPolicy.determineOutcome(finalScore);

        boolean alertRequired =
                decisionPolicy.shouldCreateAlert(finalScore);

        String summary = buildSummary(
                finalScore,
                riskLevel.name(),
                ruleHits.size()
        );

        assessment.complete(
                finalScore,
                riskLevel,
                outcome,
                summary,
                Instant.now().isBefore(startedAt)
                        ? startedAt
                        : Instant.now()
        );

        riskAssessmentRepository.save(assessment);
        alertGenerationService.generateForAssessment(assessment);

        return new RiskAssessmentResult(
                context.transaction().getTransactionRef(),
                calculatedScore,
                alertRequired,
                evaluatedResults
        );
    }

    private String buildSummary(
            int score,
            String riskLevel,
            int matchedRuleCount) {

        return "Risk score: " + score
                + ", risk level: " + riskLevel
                + ", matched rules: " + matchedRuleCount;
    }
}
