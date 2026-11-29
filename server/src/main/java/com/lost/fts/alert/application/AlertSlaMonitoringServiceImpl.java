package com.lost.fts.alert.application;

import java.time.Instant;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.alert.application.event.AlertEscalatedEvent;
import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEscalationEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEscalationRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;

@Service
public class AlertSlaMonitoringServiceImpl
        implements AlertSlaMonitoringService {

    private static final String SYSTEM_ACTOR = "SYSTEM:SLA_MONITOR";

    private static final String SLA_BREACH_REASON =
            "Alert exceeded its configured SLA deadline";

    private final AlertRepository alertRepository;
    private final AlertEscalationRepository escalationRepository;
    private final AlertOutboxEventPublisher eventPublisher;

    public AlertSlaMonitoringServiceImpl(
            AlertRepository alertRepository,
            AlertEscalationRepository escalationRepository,
            AlertOutboxEventPublisher eventPublisher) {

        this.alertRepository = alertRepository;
        this.escalationRepository = escalationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public int escalateOverdueAlerts() {

        Instant now = Instant.now();

        List<AlertEntity> overdueAlerts =
                alertRepository.findBySlaDueAtBeforeAndStatusIn(
                        now,
                        AlertStatusGroups.ESCALATION_ELIGIBLE_STATUSES
                );

        int escalatedCount = 0;

       for (AlertEntity alert : overdueAlerts) {

    AlertStatus previousStatus = alert.getStatus();

    alert.markSlaBreached(now);
    alert.escalate();

    alertRepository.saveAndFlush(alert);

    AlertEscalationEntity history =
            new AlertEscalationEntity(
                    alert,
                    previousStatus,
                    AlertStatus.ESCALATED,
                    1,
                    SLA_BREACH_REASON,
                    SYSTEM_ACTOR,
                    now
            );

    escalationRepository.save(history);

    eventPublisher.publishEscalated(
            alert,
            SLA_BREACH_REASON,
            1,
            SYSTEM_ACTOR,
            now
    );

    escalatedCount++;
}

        return escalatedCount;
    }
}