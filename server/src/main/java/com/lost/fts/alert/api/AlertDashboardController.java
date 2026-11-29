package com.lost.fts.alert.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lost.fts.alert.api.response.AlertDashboardResponse;
import com.lost.fts.alert.application.AlertDashboardService;

@RestController
@RequestMapping("/api/v1/alerts/dashboard")
public class AlertDashboardController {

    private final AlertDashboardService dashboardService;

    public AlertDashboardController(
            AlertDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('ALERT_VIEW')")
    public AlertDashboardResponse getSummary() {
        return dashboardService.getSummary();
    }
}