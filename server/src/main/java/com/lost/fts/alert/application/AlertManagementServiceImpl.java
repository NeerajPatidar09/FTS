
package com.lost.fts.alert.application;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.lost.fts.alert.api.response.AlertResponse;
import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.alert.infrastructure.persistence.AlertEvidenceRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertRepository;
import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

@Service
@Transactional
public class AlertManagementServiceImpl
        implements AlertManagementService {

    private final AlertRepository alertRepository;
    private final AlertEvidenceRepository evidenceRepository;
    private final AlertMapper alertMapper;

    public AlertManagementServiceImpl(
            AlertRepository alertRepository,
            AlertEvidenceRepository evidenceRepository,
            AlertMapper alertMapper) {

        this.alertRepository = alertRepository;
        this.evidenceRepository = evidenceRepository;
        this.alertMapper = alertMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlertResponse> search(
            AlertStatus status,
            AlertSeverity severity,
            RuleDomain domain,
            String assignedTo,
            Pageable pageable) {

        // Specification<AlertEntity> specification = Specification.where(null);
        Specification<AlertEntity> spec = (root, query, cb) -> cb.conjunction();

        // if (status != null) {
        // specification = specification.and(
        // (root, query, cb) ->
        // cb.equal(root.get("status"), status)
        // );
        // }

        // if (severity != null) {
        // specification = specification.and(
        // (root, query, cb) ->
        // cb.equal(root.get("severity"), severity)
        // );
        // }

        // if (domain != null) {
        // specification = specification.and(
        // (root, query, cb) ->
        // cb.equal(root.get("domain"), domain)
        // );
        // }

        // if (assignedTo != null && !assignedTo.isBlank()) {
        // specification = specification.and(
        // (root, query, cb) ->
        // cb.equal(root.get("assignedTo"), assignedTo.trim())
        // );
        // }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (severity != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("severity"), severity));
        }

        if (domain != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("domain"), domain));
        }

        if (assignedTo != null && !assignedTo.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignedTo"), assignedTo));
        }

        return alertRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AlertResponse getByRef(String alertRef) {
        return toResponse(findAlert(alertRef));
    }

    @Override
    public AlertResponse assign(
            String alertRef,
            String assignedTo) {

        AlertEntity alert = findAlert(alertRef);
        alert.assignTo(assignedTo);

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse acknowledge(String alertRef) {

        AlertEntity alert = findAlert(alertRef);

        alert.acknowledge(
                currentActor(),
                Instant.now());

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse investigate(String alertRef) {

        AlertEntity alert = findAlert(alertRef);
        alert.startInvestigation(currentActor());

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse escalate(String alertRef) {

        AlertEntity alert = findAlert(alertRef);
        alert.escalate();

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse resolve(
            String alertRef,
            String resolutionCode) {

        AlertEntity alert = findAlert(alertRef);

        alert.resolve(
                resolutionCode,
                currentActor(),
                Instant.now());

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse markFalsePositive(
            String alertRef,
            String resolutionCode) {

        AlertEntity alert = findAlert(alertRef);

        alert.markFalsePositive(
                resolutionCode,
                currentActor(),
                Instant.now());

        return saveAndMap(alert);
    }

    @Override
    public AlertResponse close(String alertRef) {

        AlertEntity alert = findAlert(alertRef);
        alert.close();

        return saveAndMap(alert);
    }

    private AlertEntity findAlert(String alertRef) {

        if (alertRef == null || alertRef.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Alert reference is required");
        }

        return alertRepository.findByAlertRef(alertRef.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Alert not found"));
    }

    private AlertResponse saveAndMap(AlertEntity alert) {

        AlertEntity saved = alertRepository.saveAndFlush(alert);

        return toResponse(saved);
    }

    private AlertResponse toResponse(AlertEntity alert) {

        return alertMapper.toResponse(
                alert,
                evidenceRepository.findByAlertId(alert.getId()));
    }

    private String currentActor() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user is required");
        }

        return authentication.getName();
    }
}
