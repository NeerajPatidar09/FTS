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
        );
    }
}