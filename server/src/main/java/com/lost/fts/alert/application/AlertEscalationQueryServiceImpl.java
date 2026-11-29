package com.lost.fts.alert.application;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.lost.fts.alert.api.response.AlertEscalationResponse;
import com.lost.fts.alert.infrastructure.persistence.AlertEscalationRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertRepository;

@Service
@Transactional(readOnly = true)
public class AlertEscalationQueryServiceImpl
        implements AlertEscalationQueryService {

    private final AlertRepository alertRepository;
    private final AlertEscalationRepository escalationRepository;

    public AlertEscalationQueryServiceImpl(
            AlertRepository alertRepository,
            AlertEscalationRepository escalationRepository) {

        this.alertRepository = alertRepository;
        this.escalationRepository = escalationRepository;
    }

    @Override
    public List<AlertEscalationResponse> getHistory(String alertRef) {

        var alert = alertRepository.findByAlertRef(alertRef)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Alert not found"
                ));

        return escalationRepository
                .findByAlertIdOrderByEscalatedAtDesc(alert.getId())
                .stream()
                .map(history -> new AlertEscalationResponse(
                        history.getId(),
                        alert.getAlertRef(),
                        history.getPreviousStatus(),
                        history.getNewStatus(),
                        history.getEscalationLevel(),
                        history.getReason(),
                        history.getEscalatedBy(),
                        history.getEscalatedAt()
                ))
                .toList();
    }
}