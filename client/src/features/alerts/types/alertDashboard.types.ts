export interface AlertDashboardSummary {
    alertsByStatus: Record<string, number>;
    alertsBySeverity: Record<string, number>;
    alertsByDomain: Record<string, number>;
    totalOpenAlerts: number;
    overdueOpenAlerts: number;
}
