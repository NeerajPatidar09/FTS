package com.lost.fts.alert.infrastructure.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.lost.fts.alert.application.AlertSlaMonitoringService;

@Component
@ConditionalOnProperty(
        prefix = "ews.alert.sla-monitor",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AlertSlaScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(AlertSlaScheduler.class);

    private final AlertSlaMonitoringService monitoringService;

    public AlertSlaScheduler(
            AlertSlaMonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @Scheduled(
            fixedDelayString =
                    "${ews.alert.sla-monitor.fixed-delay-ms:60000}"
    )
    public void monitorOverdueAlerts() {

        int escalatedCount = monitoringService.escalateOverdueAlerts();

        if (escalatedCount > 0) {
            log.info(
                    "SLA monitoring escalated {} overdue alerts",
                    escalatedCount
            );
        }
    }
}