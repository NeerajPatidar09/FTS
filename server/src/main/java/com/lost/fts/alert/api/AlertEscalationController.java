package com.lost.fts.alert.api;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lost.fts.alert.api.response.AlertEscalationResponse;
import com.lost.fts.alert.application.AlertEscalationQueryService;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertEscalationController {

    private final AlertEscalationQueryService queryService;

    public AlertEscalationController(
            AlertEscalationQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/{alertRef}/escalations")
    @PreAuthorize("hasAuthority('ALERT_VIEW')")
    public List<AlertEscalationResponse> getEscalationHistory(
            @PathVariable String alertRef) {

        return queryService.getHistory(alertRef);
    }
}