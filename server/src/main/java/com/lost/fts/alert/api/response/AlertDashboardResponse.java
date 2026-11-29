package com.lost.fts.alert.api.response;

import java.util.Map;

import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

public record AlertDashboardResponse(
        Map<AlertStatus, Long> alertsByStatus,
        Map<AlertSeverity, Long> alertsBySeverity,
        Map<RuleDomain, Long> alertsByDomain,
        long totalOpenAlerts,
        long overdueOpenAlerts
) {
    public AlertDashboardResponse {
        alertsByStatus = Map.copyOf(alertsByStatus);
        alertsBySeverity = Map.copyOf(alertsBySeverity);
        alertsByDomain = Map.copyOf(alertsByDomain);
    }
}