
package com.lost.fts.alert.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.lost.fts.alert.api.request.AlertAssignRequest;
import com.lost.fts.alert.api.request.AlertResolutionRequest;
import com.lost.fts.alert.api.response.AlertResponse;
import com.lost.fts.alert.application.AlertManagementService;
import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/alerts")
@Validated
public class AlertController {

    private final AlertManagementService alertManagementService;

    public AlertController(
            AlertManagementService alertManagementService) {
        this.alertManagementService = alertManagementService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ALERT_VIEW')")
    public Page<AlertResponse> search(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) AlertSeverity severity,
            @RequestParam(required = false) RuleDomain domain,
            @RequestParam(required = false) String assignedTo,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return alertManagementService.search(
                status,
                severity,
                domain,
                assignedTo,
                pageable
        );
    }

    @GetMapping("/{alertRef}")
    @PreAuthorize("hasAuthority('ALERT_VIEW')")
    public AlertResponse getByRef(
            @PathVariable String alertRef) {

        return alertManagementService.getByRef(alertRef);
    }

    @PatchMapping("/{alertRef}/assign")
    @PreAuthorize("hasAuthority('ALERT_ASSIGN')")
    public AlertResponse assign(
            @PathVariable String alertRef,
            @Valid @RequestBody AlertAssignRequest request) {

        return alertManagementService.assign(
                alertRef,
                request.assignedTo()
        );
    }

    @PostMapping("/{alertRef}/acknowledge")
    @PreAuthorize("hasAuthority('ALERT_UPDATE')")
    public AlertResponse acknowledge(
            @PathVariable String alertRef) {

        return alertManagementService.acknowledge(alertRef);
    }

    @PostMapping("/{alertRef}/investigate")
    @PreAuthorize("hasAuthority('ALERT_UPDATE')")
    public AlertResponse investigate(
            @PathVariable String alertRef) {

        return alertManagementService.investigate(alertRef);
    }

    @PostMapping("/{alertRef}/escalate")
    @PreAuthorize("hasAuthority('ALERT_ESCALATE')")
    public AlertResponse escalate(
            @PathVariable String alertRef) {

        return alertManagementService.escalate(alertRef);
    }

    @PostMapping("/{alertRef}/resolve")
    @PreAuthorize("hasAuthority('ALERT_CLOSE')")
    public AlertResponse resolve(
            @PathVariable String alertRef,
            @Valid @RequestBody AlertResolutionRequest request) {

        return alertManagementService.resolve(
                alertRef,
                request.resolutionCode()
        );
    }

    @PostMapping("/{alertRef}/false-positive")
    @PreAuthorize("hasAuthority('ALERT_CLOSE')")
    public AlertResponse markFalsePositive(
            @PathVariable String alertRef,
            @Valid @RequestBody AlertResolutionRequest request) {

        return alertManagementService.markFalsePositive(
                alertRef,
                request.resolutionCode()
        );
    }

    @PostMapping("/{alertRef}/close")
    @PreAuthorize("hasAuthority('ALERT_CLOSE')")
    public AlertResponse close(
            @PathVariable String alertRef) {

        return alertManagementService.close(alertRef);
    }
}
