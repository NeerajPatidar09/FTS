
import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Activity,
  AlertCircle,
  AlertTriangle,
  Bell,
  CheckCircle2,
  Clock,
  RefreshCw,
  ShieldAlert,
  ShieldCheck,
  Siren,
} from "lucide-react";

import { getAlertDashboardSummary } from "../api/alertDashboardApi";
import type { AlertDashboardSummary } from "../types/alertDashboard.types";
import "./AlertDashboardPage.css";

const STATUS_ITEMS = [
  { key: "NEW", label: "New", color: "#3b82f6" },
  { key: "ACKNOWLEDGED", label: "Acknowledged", color: "#8b5cf6" },
  { key: "UNDERINVESTIGATION", label: "Under Investigation", color: "#f59e0b" },
  { key: "ESCALATED", label: "Escalated", color: "#ef4444" },
  { key: "RESOLVED", label: "Resolved", color: "#16a34a" },
  { key: "FALSEPOSITIVE", label: "False Positive", color: "#94a3b8" },
  { key: "CLOSED", label: "Closed", color: "#64748b" },
] as const;

const SEVERITY_ITEMS = [
  { key: "CRITICAL", label: "Critical", color: "#dc2626" },
  { key: "HIGH", label: "High", color: "#eab308" },
  { key: "MEDIUM", label: "Medium", color: "#3b82f6" },
  { key: "LOW", label: "Low", color: "#64748b" },
] as const;

const DOMAIN_ITEMS = [
  { key: "AML", label: "AML" },
  { key: "KYC", label: "KYC" },
  { key: "FRAUD", label: "Fraud" },
  { key: "INTERNALFRAUD", label: "Internal Fraud" },
  { key: "CREDITRISK", label: "Credit Risk" },
  { key: "OPERATIONALRISK", label: "Operational Risk" },
  { key: "CUSTOMERPROTECTION", label: "Customer Protection" },
  { key: "REGULATORYCOMPLIANCE", label: "Regulatory Compliance" },
] as const;

const EMPTY_SUMMARY: AlertDashboardSummary = {
  alertsByStatus: {},
  alertsBySeverity: {},
  alertsByDomain: {},
  totalOpenAlerts: 0,
  overdueOpenAlerts: 0,
};

const numberFormat = new Intl.NumberFormat("en-IN");

const formatNumber = (value: number) => numberFormat.format(value);

const getCount = (
  data: Record<string, number>,
  key: string
): number => {
  const value = data[key];
  return typeof value === "number" && Number.isFinite(value) ? value : 0;
};

export default function AlertDashboardPage() {
  const [summary, setSummary] = useState<AlertDashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const loadDashboard = useCallback(async (refresh = false) => {
    try {
      refresh ? setRefreshing(true) : setLoading(true);
      setError("");

      const response = await getAlertDashboardSummary();
      setSummary(response);
    } catch (err: any) {
      setError(
        err?.response?.data?.message ||
        err?.message ||
        "Unable to load alert dashboard."
      );
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    void loadDashboard();
  }, [loadDashboard]);

  const data = summary ?? EMPTY_SUMMARY;

  const totalAlerts = useMemo(
    () =>
      Object.values(data.alertsByStatus).reduce(
        (total, count) => total + (Number.isFinite(count) ? count : 0),
        0
      ),
    [data.alertsByStatus]
  );

  const totalSeverity = useMemo(
    () =>
      Object.values(data.alertsBySeverity).reduce(
        (total, count) => total + (Number.isFinite(count) ? count : 0),
        0
      ),
    [data.alertsBySeverity]
  );

  const totalDomain = useMemo(
    () =>
      Object.values(data.alertsByDomain).reduce(
        (total, count) => total + (Number.isFinite(count) ? count : 0),
        0
      ),
    [data.alertsByDomain]
  );

  const resolvedAlerts = getCount(data.alertsByStatus, "RESOLVED");
  const criticalAlerts = getCount(data.alertsBySeverity, "CRITICAL");
  const highAlerts = getCount(data.alertsBySeverity, "HIGH");

  const statusSegments = useMemo(() => {
    if (totalAlerts === 0) return "var(--surface-tertiary)";

    let current = 0;

    return STATUS_ITEMS.map((item) => {
      const count = getCount(data.alertsByStatus, item.key);
      const start = current;
      current += (count / totalAlerts) * 100;

      return `${item.color} ${start}% ${current}%`;
    }).join(", ");
  }, [data.alertsByStatus, totalAlerts]);

  if (loading) {
    return (
      <div className="alert-dashboard-loading">
        <RefreshCw size={20} className="alert-dashboard-spin" />
        <span>Loading alert dashboard...</span>
      </div>
    );
  }

  return (
    <main className="alert-dashboard">
      {/* Header */}

      <header className="alert-dashboard-header">
        <div>
          <h1>Alerts Overview</h1>
          <p>
            Monitor alert status, severity and risk-domain distribution.
          </p>
        </div>

        <button
          type="button"
          className="alert-dashboard-refresh"
          onClick={() => void loadDashboard(true)}
          disabled={refreshing}
        >
          <RefreshCw
            size={14}
            className={refreshing ? "alert-dashboard-spin" : ""}
          />
          {refreshing ? "Refreshing..." : "Refresh"}
        </button>
      </header>

      {error && (
        <div className="alert-dashboard-error">
          <AlertCircle size={16} />
          <span>{error}</span>
          <button type="button" onClick={() => void loadDashboard()}>
            Retry
          </button>
        </div>
      )}

      {/* KPI cards */}

      <section className="alert-kpi-grid">
        <article className="alert-kpi-card blue">
          <div className="alert-kpi-icon">
            <Bell size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>Total Alerts</span>
            <strong>{formatNumber(totalAlerts)}</strong>
            <small>All alert statuses</small>
          </div>
        </article>

        <article className="alert-kpi-card orange">
          <div className="alert-kpi-icon">
            <ShieldAlert size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>Open Alerts</span>
            <strong>{formatNumber(data.totalOpenAlerts)}</strong>
            <small>Require attention</small>
          </div>
        </article>

        <article className="alert-kpi-card red">
          <div className="alert-kpi-icon">
            <Clock size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>Overdue Alerts</span>
            <strong>{formatNumber(data.overdueOpenAlerts)}</strong>
            <small>Past due time</small>
          </div>
        </article>

        <article className="alert-kpi-card green">
          <div className="alert-kpi-icon">
            <CheckCircle2 size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>Resolved</span>
            <strong>{formatNumber(resolvedAlerts)}</strong>
            <small>Resolved alerts</small>
          </div>
        </article>

        <article className="alert-kpi-card red">
          <div className="alert-kpi-icon">
            <Siren size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>Critical Alerts</span>
            <strong>{formatNumber(criticalAlerts)}</strong>
            <small>Critical severity</small>
          </div>
        </article>

        <article className="alert-kpi-card purple">
          <div className="alert-kpi-icon">
            <AlertTriangle size={20} />
          </div>
          <div className="alert-kpi-content">
            <span>High Alerts</span>
            <strong>{formatNumber(highAlerts)}</strong>
            <small>High severity</small>
          </div>
        </article>
      </section>

      {/* Main analytics row */}

      <section className="alert-analytics-grid">
        {/* Status donut */}

        <article className="alert-dashboard-panel">
          <div className="alert-panel-heading">
            <div>
              <h2>Alerts by Status</h2>
              <p>Current workflow distribution</p>
            </div>
            <span className="alert-panel-heading-icon">
              <Activity size={17} />
            </span>
          </div>

          <div className="alert-status-chart-layout">
            <div
              className="alert-status-donut"
              style={{ background: `conic-gradient(${statusSegments})` }}
              role="img"
              aria-label={`Alert status distribution: ${formatNumber(totalAlerts)} total alerts`}
            >
              <div className="alert-status-donut-center">
                <strong>{formatNumber(totalAlerts)}</strong>
                <span>Total Alerts</span>
              </div>
            </div>

            <div className="alert-chart-legend">
              {STATUS_ITEMS.map((item) => {
                const count = getCount(data.alertsByStatus, item.key);
                const percentage =
                  totalAlerts > 0 ? (count / totalAlerts) * 100 : 0;

                return (
                  <div className="alert-legend-row" key={item.key}>
                    <span
                      className="alert-legend-dot"
                      style={{ backgroundColor: item.color }}
                    />
                    <span className="alert-legend-label">{item.label}</span>
                    <strong>{formatNumber(count)}</strong>
                    <small>{percentage.toFixed(1)}%</small>
                  </div>
                );
              })}
            </div>
          </div>
        </article>

        {/* Severity */}

        {/* Severity donut */}

        <article className="alert-dashboard-panel">
          <div className="alert-panel-heading">
            <div>
              <h2>Alerts by Severity</h2>
              <p>Severity-level distribution</p>
            </div>
            <span className="alert-panel-heading-icon">
              <AlertTriangle size={17} />
            </span>
          </div>

          <div className="alert-status-chart-layout">
            <div
              className="alert-status-donut"
              style={{
                background:
                  totalSeverity === 0
                    ? "var(--surface-hover)"
                    : `conic-gradient(${SEVERITY_ITEMS.map((item, index) => {
                      const count = getCount(data.alertsBySeverity, item.key);
                      const previousCount = SEVERITY_ITEMS
                        .slice(0, index)
                        .reduce(
                          (total, previous) =>
                            total +
                            getCount(data.alertsBySeverity, previous.key),
                          0
                        );

                      const start = (previousCount / totalSeverity) * 100;
                      const end = ((previousCount + count) / totalSeverity) * 100;

                      return `${item.color} ${start}% ${end}%`;
                    }).join(", ")})`,
              }}
              role="img"
              aria-label={`Severity distribution: ${formatNumber(totalSeverity)} total alerts`}
            >
              <div className="alert-status-donut-center">
                <strong>{formatNumber(totalSeverity)}</strong>
                <span>Total Alerts</span>
              </div>
            </div>

            <div className="alert-chart-legend">
              {SEVERITY_ITEMS.map((item) => {
                const count = getCount(data.alertsBySeverity, item.key);
                const percentage =
                  totalSeverity > 0
                    ? (count / totalSeverity) * 100
                    : 0;

                return (
                  <div className="alert-legend-row" key={item.key}>
                    <span
                      className="alert-legend-dot"
                      style={{ backgroundColor: item.color }}
                    />
                    <span className="alert-legend-label">{item.label}</span>
                    <strong>{formatNumber(count)}</strong>
                    <small>{percentage.toFixed(1)}%</small>
                  </div>
                );
              })}
            </div>
          </div>
        </article>

        {/* Domain */}

        <article className="alert-dashboard-panel alert-domain-panel">
          <div className="alert-panel-heading">
            <div>
              <h2>Alerts by Domain</h2>
              <p>Business and compliance areas</p>
            </div>
            <span className="alert-panel-heading-icon">
              <ShieldCheck size={17} />
            </span>
          </div>

          <div className="alert-chart-total">
            <span>Total Domain Records</span>
            <strong>{formatNumber(totalDomain)}</strong>
          </div>

          <div className="alert-domain-list">
            {DOMAIN_ITEMS.map((item) => {
              const count = getCount(data.alertsByDomain, item.key);
              const percentage =
                totalDomain > 0 ? (count / totalDomain) * 100 : 0;

              return (
                <div className="alert-domain-row" key={item.key}>
                  <div className="alert-domain-row-heading">
                    <span>{item.label}</span>
                    <strong>{formatNumber(count)}</strong>
                  </div>

                  <div className="alert-horizontal-track">
                    <div
                      className="alert-horizontal-fill domain-fill"
                      style={{ width: `${percentage}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </article>
      </section>

      {/* Operational summary */}

      <section className="alert-operational-grid">
        <article className="alert-dashboard-panel alert-operational-card">
          <div className="alert-panel-heading">
            <div>
              <h2>Operational Summary</h2>
              <p>Current alert workload</p>
            </div>
            <span className="alert-panel-heading-icon">
              <ShieldAlert size={17} />
            </span>
          </div>

          <div className="alert-operational-metrics">
            <div className="alert-operational-metric">
              <span className="metric-dot orange-dot" />
              <span>Open Alerts</span>
              <strong>{formatNumber(data.totalOpenAlerts)}</strong>
            </div>

            <div className="alert-operational-metric">
              <span className="metric-dot red-dot" />
              <span>Overdue Open Alerts</span>
              <strong>{formatNumber(data.overdueOpenAlerts)}</strong>
            </div>

            <div className="alert-operational-metric">
              <span className="metric-dot green-dot" />
              <span>Resolved Alerts</span>
              <strong>{formatNumber(resolvedAlerts)}</strong>
            </div>
          </div>
        </article>

        <article className="alert-dashboard-panel alert-attention-card">
          <div className="alert-panel-heading">
            <div>
              <h2>Attention Required</h2>
              <p>High-priority alert indicators</p>
            </div>
            <span className="alert-panel-heading-icon">
              <Siren size={17} />
            </span>
          </div>

          <div className="alert-attention-items">
            <div>
              <span className="attention-icon critical">
                <AlertTriangle size={17} />
              </span>
              <span>Critical severity</span>
              <strong>{formatNumber(criticalAlerts)}</strong>
            </div>

            <div>
              <span className="attention-icon overdue">
                <Clock size={17} />
              </span>
              <span>Overdue open alerts</span>
              <strong>{formatNumber(data.overdueOpenAlerts)}</strong>
            </div>
          </div>
        </article>
      </section>
    </main>
  );
}
