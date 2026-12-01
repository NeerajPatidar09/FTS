package com.lost.fts.alert.application;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.alert.api.response.AlertDashboardResponse;
import com.lost.fts.alert.infrastructure.persistence.AlertRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

@Service
@Transactional(readOnly = true)
public class AlertDashboardServiceImpl implements AlertDashboardService {

    private final AlertRepository alertRepository;

    public AlertDashboardServiceImpl(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public AlertDashboardResponse getSummary() {
        /*
        Map<AlertStatus, Long> statusCounts =
                new EnumMap<>(AlertStatus.class);

        for (AlertStatus status : AlertStatus.values()) {
            statusCounts.put(status, alertRepository.countByStatus(status));
        }

        Map<AlertSeverity, Long> severityCounts =
                new EnumMap<>(AlertSeverity.class);

        for (AlertSeverity severity : AlertSeverity.values()) {
            severityCounts.put(
                    severity,
                    alertRepository.countBySeverity(severity)
            );
        }

        Map<RuleDomain, Long> domainCounts =
                new EnumMap<>(RuleDomain.class);

        for (RuleDomain domain : RuleDomain.values()) {
            domainCounts.put(
                    domain,
                    alertRepository.countByDomain(domain)
            );
        }

        Instant now = Instant.now();

        long totalOpenAlerts = AlertStatusGroups.OPEN_STATUSES.stream()
                .mapToLong(alertRepository::countByStatus)
                .sum();

        long overdueOpenAlerts =
                alertRepository.countBySlaDueAtBeforeAndStatusIn(
                        now,
                        AlertStatusGroups.OPEN_STATUSES
                );

        return new AlertDashboardResponse(
                statusCounts,
                severityCounts,
                domainCounts,
                totalOpenAlerts,
                overdueOpenAlerts
        );*/

        Map<AlertStatus, Long> statusCounts = new EnumMap<>(AlertStatus.class);
        statusCounts.put(AlertStatus.NEW, 8l);
        statusCounts.put(AlertStatus.ACKNOWLEDGED, 20l);
        statusCounts.put(AlertStatus.UNDERINVESTIGATION, 82l);
        statusCounts.put(AlertStatus.ESCALATED, 28l);
        statusCounts.put(AlertStatus.RESOLVED, 20l);
        statusCounts.put(AlertStatus.FALSEPOSITIVE, 5l);
        statusCounts.put(AlertStatus.CLOSED, 50l);

        Map<AlertSeverity, Long> severityCounts = new EnumMap<>(AlertSeverity.class);
        severityCounts.put(AlertSeverity.LOW, 20l);
        severityCounts.put(AlertSeverity.MEDIUM, 70l);
        severityCounts.put(AlertSeverity.HIGH, 55l);
        severityCounts.put(AlertSeverity.CRITICAL, 43l);

        Map<RuleDomain, Long> domainCounts = new EnumMap<>(RuleDomain.class);
        domainCounts.put(RuleDomain.AML, 290l);
        domainCounts.put(RuleDomain.FRAUD, 394l);
        domainCounts.put(RuleDomain.KYC, 430l);
        domainCounts.put(RuleDomain.CREDITRISK, 349l);
        domainCounts.put(RuleDomain.REGULATORYCOMPLIANCE, 495l);
        domainCounts.put(RuleDomain.OPERATIONALRISK, 58l);
        domainCounts.put(RuleDomain.INTERNALFRAUD, 600l);
        domainCounts.put(RuleDomain.CUSTOMERPROTECTION, 232l);
        long totalOpenAlerts = 540l;
        long overdueOpenAlerts =435l;
        return new AlertDashboardResponse(
                statusCounts,
                severityCounts,
                domainCounts,
                totalOpenAlerts,
                overdueOpenAlerts
        );
    }
}