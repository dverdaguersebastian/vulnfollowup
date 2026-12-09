import { useState } from "react";
import { triggerAsyncReport } from "../api";
import { SEVERITY_ORDER, STATUS_ORDER, t } from "../i18n";
import {
  AsyncJobItem,
  AuthSession,
  DashboardSummary,
  Language,
  Severity,
  TicProviderItem,
  VulnerabilityItem,
  VulnerabilityStatus
} from "../types";
import {
  exportVulnerabilitiesCsv,
  exportVulnerabilitiesHtml,
  exportVulnerabilitiesJson
} from "../utils/cvss";

interface DashboardViewProps {
  session: AuthSession;
  lang: Language;
  summary: DashboardSummary | null;
  vulnerabilities: VulnerabilityItem[];
  providers: TicProviderItem[];
  loading: boolean;
  error: string | null;
  onFilterBySeverity: (sev: Severity) => void;
  onFilterByStatus: (st: VulnerabilityStatus) => void;
}

const SEVERITY_COLORS: Record<Severity, string> = {
  CRITICA: "#dc2626",
  ALTA: "#ea580c",
  MEDIA: "#ca8a04",
  BAJA: "#16a34a",
  NINGUNA: "#64748b"
};

const STATUS_COLORS: Record<VulnerabilityStatus, string> = {
  ABIERTA: "#dc2626",
  PENDIENTE_REMEDIACION: "#d97706",
  RESUELTA: "#2563eb",
  CERRADA: "#16a34a"
};

export function DashboardView({
  session,
  lang,
  summary,
  vulnerabilities,
  providers,
  loading,
  error,
  onFilterBySeverity,
  onFilterByStatus
}: DashboardViewProps) {
  const dict = t(lang);
  const [asyncJob, setAsyncJob] = useState<AsyncJobItem | null>(null);
  const [asyncError, setAsyncError] = useState<string | null>(null);
  const [runningJob, setRunningJob] = useState(false);

  const openAndPending = vulnerabilities.filter(
    (v) => v.status === "ABIERTA" || v.status === "PENDIENTE_REMEDIACION"
  );
  const atRiskProviders = providers.filter((p) => p.doraStatus === "EN_RIESGO").length;
  const canMutate = session.role === "ADMIN" || session.role === "ANALYST";

  async function handleRunAsyncReport() {
    setRunningJob(true);
    setAsyncError(null);
    try {
      const job = await triggerAsyncReport(session);
      setAsyncJob(job);
    } catch (err) {
      setAsyncError(err instanceof Error ? err.message : "Error");
    } finally {
      setRunningJob(false);
    }
  }

  if (loading && !summary) {
    return (
      <div className="status-box" role="status">
        {dict.app.loading}
      </div>
    );
  }

  if (error && !summary) {
    return (
      <div className="alert-error" role="alert">
        ⚠ {error}
      </div>
    );
  }

  if (!summary) {
    return <div className="status-box">{dict.dashboard.noSummary}</div>;
  }

  const openCount =
    (summary.byStatus?.ABIERTA ?? 0) + (summary.byStatus?.PENDIENTE_REMEDIACION ?? 0);

  const maxSev = Math.max(1, ...SEVERITY_ORDER.map((s) => summary.bySeverity?.[s] ?? 0));
  const maxSt = Math.max(1, ...STATUS_ORDER.map((s) => summary.byStatus?.[s] ?? 0));

  return (
    <div className="dashboard-stack">
      <section className="kpi-grid" aria-label={dict.dashboard.title}>
        <article className="kpi-card">
          <span className="kpi-label">{dict.dashboard.kpiTotalVulns}</span>
          <strong className="kpi-value">{summary.totalVulnerabilities}</strong>
        </article>
        <article className="kpi-card kpi-card-warn">
          <span className="kpi-label">{dict.dashboard.kpiOpenPending}</span>
          <strong className="kpi-value">{openCount}</strong>
        </article>
        <article className="kpi-card">
          <span className="kpi-label">{dict.dashboard.kpiAvgScore}</span>
          <strong className="kpi-value">{summary.averageBaseScore.toFixed(1)} / 10</strong>
        </article>
        <article className="kpi-card">
          <span className="kpi-label">{dict.dashboard.kpiAssets}</span>
          <strong className="kpi-value">{summary.totalAssets}</strong>
        </article>
        <article className="kpi-card">
          <span className="kpi-label">{dict.dashboard.kpiProviders}</span>
          <strong className="kpi-value">{summary.activeProviders}</strong>
          <span className="kpi-sub">
            {atRiskProviders} {dict.dashboard.kpiAtRiskSuffix}
          </span>
        </article>
      </section>

      <section className="charts-grid">
        <article className="panel-card">
          <h2 className="panel-title">{dict.dashboard.chartSeverityTitle}</h2>
          <p className="panel-hint">{dict.dashboard.chartSeverityHint}</p>
          <div className="svg-chart-wrap">
            {SEVERITY_ORDER.map((sev) => {
              const count = summary.bySeverity?.[sev] ?? 0;
              const pct = Math.round((count / maxSev) * 100);
              return (
                <button
                  key={sev}
                  type="button"
                  className="chart-bar-btn"
                  onClick={() => onFilterBySeverity(sev)}
                  aria-label={`${dict.severityLabels[sev]}: ${count}`}
                >
                  <span className="chart-bar-label">{dict.severityLabels[sev]}</span>
                  <svg className="chart-bar-svg" viewBox="0 0 220 22" role="img" aria-hidden="true">
                    <rect x="0" y="3" width="220" height="16" rx="4" fill="#e2e8f0" />
                    <rect
                      x="0"
                      y="3"
                      width={Math.max(count > 0 ? 8 : 0, (220 * pct) / 100)}
                      height="16"
                      rx="4"
                      fill={SEVERITY_COLORS[sev]}
                    />
                  </svg>
                  <span className="chart-bar-count">{count}</span>
                </button>
              );
            })}
          </div>
        </article>

        <article className="panel-card">
          <h2 className="panel-title">{dict.dashboard.chartStatusTitle}</h2>
          <p className="panel-hint">{dict.dashboard.chartStatusHint}</p>
          <div className="svg-chart-wrap">
            {STATUS_ORDER.map((st) => {
              const count = summary.byStatus?.[st] ?? 0;
              const pct = Math.round((count / maxSt) * 100);
              return (
                <button
                  key={st}
                  type="button"
                  className="chart-bar-btn"
                  onClick={() => onFilterByStatus(st)}
                  aria-label={`${dict.statusLabels[st]}: ${count}`}
                >
                  <span className="chart-bar-label">{dict.statusLabels[st]}</span>
                  <svg className="chart-bar-svg" viewBox="0 0 220 22" role="img" aria-hidden="true">
                    <rect x="0" y="3" width="220" height="16" rx="4" fill="#e2e8f0" />
                    <rect
                      x="0"
                      y="3"
                      width={Math.max(count > 0 ? 8 : 0, (220 * pct) / 100)}
                      height="16"
                      rx="4"
                      fill={STATUS_COLORS[st]}
                    />
                  </svg>
                  <span className="chart-bar-count">{count}</span>
                </button>
              );
            })}
          </div>
        </article>
      </section>

      <section className="panel-card">
        <h2 className="panel-title">{dict.dashboard.reportsTitle}</h2>
        <p className="panel-hint" style={{ marginBottom: "0.9rem" }}>
          {dict.dashboard.reportsDesc} ({openAndPending.length})
        </p>
        <div className="toolbar-actions">
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() =>
              exportVulnerabilitiesCsv(openAndPending, "vulnfollowup-abiertas-pendientes.csv")
            }
          >
            ⬇ {dict.dashboard.exportOpenCsv}
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() =>
              exportVulnerabilitiesHtml(
                openAndPending,
                "VulnFollowUp — Vulnerabilidades Abiertas y Pendientes",
                "vulnfollowup-informe-evidencia.html"
              )
            }
          >
            🖨 {dict.dashboard.exportOpenHtml}
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() =>
              exportVulnerabilitiesJson(openAndPending, "vulnfollowup-abiertas-pendientes.json")
            }
          >
            ⬇ {dict.dashboard.exportOpenJson}
          </button>
          {canMutate && (
            <button
              type="button"
              className="btn btn-primary-inline"
              disabled={runningJob}
              onClick={() => void handleRunAsyncReport()}
            >
              ⚙ {runningJob ? dict.app.loading : dict.dashboard.triggerAsyncReport}
            </button>
          )}
        </div>
        {asyncError && (
          <div className="alert-error" role="alert">
            ⚠ {asyncError}
          </div>
        )}
        {asyncJob && (
          <div className="alert-success" role="status">
            ✓ {dict.dashboard.asyncJobCreated} <span className="mono">{asyncJob.jobId}</span> (
            {asyncJob.status}) {asyncJob.message ? `— ${asyncJob.message}` : ""}
          </div>
        )}
      </section>
    </div>
  );
}
