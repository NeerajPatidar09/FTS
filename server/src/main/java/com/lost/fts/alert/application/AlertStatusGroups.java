package com.lost.fts.alert.application;

import java.util.List;

import com.lost.fts.alert.infrastructure.persistence.AlertStatus;

public final class AlertStatusGroups {

    private AlertStatusGroups() {
    }

    public static final List<AlertStatus> OPEN_STATUSES = List.of(
            AlertStatus.NEW,
            AlertStatus.ACKNOWLEDGED,
            AlertStatus.UNDERINVESTIGATION,
            AlertStatus.ESCALATED
    );

    public static final List<AlertStatus> ESCALATION_ELIGIBLE_STATUSES = List.of(
            AlertStatus.NEW,
            AlertStatus.ACKNOWLEDGED,
            AlertStatus.UNDERINVESTIGATION
    );
}