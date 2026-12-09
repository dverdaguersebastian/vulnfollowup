import React, { useMemo, useRef, useState } from "react";
import { importVulnerabilitiesJson } from "../api";
import { SEVERITY_ORDER, STATUS_ORDER, t } from "../i18n";
import {
  AssetItem,
  AuthSession,
  ImportReport,
  Language,
  Severity,
  VulnerabilityItem,
  VulnerabilityStatus
} from "../types";
import {
  exportVulnerabilitiesCsv,
  exportVulnerabilitiesHtml,
  exportVulnerabilitiesJson
} from "../utils/cvss";
import { SeverityBadge, StatusPill } from "./SeverityBadge";
import { VulnerabilityDetailModal } from "./VulnerabilityDetailModal";
import { VulnerabilityFormModal } from "./VulnerabilityFormModal";

export interface VulnFilterState {
  search: string;
  severity: Severity | "";
  status: VulnerabilityStatus | "";
  assetName: string;
  responsible: string;
  minScore: string;
  maxScore: string;
  sortBy: "score_desc" | "score_asc" | "date_desc" | "cve_asc" | "status";
}

interface VulnerabilitiesViewProps {
  session: AuthSession;
  lang: Language;
  vulnerabilities: VulnerabilityItem[];
  assets: AssetItem[];
  loading: boolean;
  error: string | null;
  filters: VulnFilterState;
  onFiltersChange: (next: VulnFilterState) => void;
  onRefreshAll: () => Promise<void>;
}

export function VulnerabilitiesView({
  session,
  lang,
  vulnerabilities,
  assets,
  loading,
  error,
  filters,
  onFiltersChange,
  onRefreshAll
}: VulnerabilitiesViewProps) {
  const dict = t(lang);
  const canMutate = session.role === "ADMIN" || session.role === "ANALYST";
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const [selectedVulnId, setSelectedVulnId] = useState<number | null>(null);
  const [showCreateModal, setShowCreateModal] = useState(false);

  const [importing, setImporting] = useState(false);
  const [importReport, setImportReport] = useState<ImportReport | null>(null);
  const [importError, setImportError] = useState<string | null>(null);
  const [bannerSuccess, setBannerSuccess] = useState<string | null>(null);

  const filteredAndSorted = useMemo(() => {
    const q = filters.search.trim().toLowerCase();
    const respQ = filters.responsible.trim().toLowerCase();
    const minVal = filters.minScore.trim() !== "" ? Number(filters.minScore) : null;
    const maxVal = filters.maxScore.trim() !== "" ? Number(filters.maxScore) : null;

    const list = vulnerabilities.filter((v) => {
      if (filters.severity && (v.severity || "").toUpperCase() !== filters.severity) {
        return false;
      }
      if (filters.status && (v.status || "").toUpperCase() !== filters.status) {
        return false;
      }
      if (
        filters.assetName &&
        !v.affectedAssets.some((a) => a.toLowerCase() === filters.assetName.toLowerCase())
      ) {
        return false;
      }
      if (respQ) {
        const resp = (v.assignedToUsername || dict.vulns.unassigned).toLowerCase();
        if (!resp.includes(respQ)) return false;
      }
      if (minVal != null && !Number.isNaN(minVal)) {
        if (v.baseScore == null || v.baseScore < minVal) return false;
      }
      if (maxVal != null && !Number.isNaN(maxVal)) {
        if (v.baseScore == null || v.baseScore > maxVal) return false;
      }
      if (q) {
        const haystack = [
          v.cveId,
          v.title,
          v.assignedToUsername || "",
          v.affectedAssets.join(" ")
        ]
          .join(" ")
          .toLowerCase();
        if (!haystack.includes(q)) return false;
      }
      return true;
    });

    const sorted = [...list];
    sorted.sort((a, b) => {
      if (filters.sortBy === "score_desc") {
        return (b.baseScore ?? -1) - (a.baseScore ?? -1) || a.id - b.id;
      }
      if (filters.sortBy === "score_asc") {
        return (a.baseScore ?? 99) - (b.baseScore ?? 99) || a.id - b.id;
      }
      if (filters.sortBy === "date_desc") {
        return (b.reportedDate || "").localeCompare(a.reportedDate || "");
      }
      if (filters.sortBy === "status") {
        return a.status.localeCompare(b.status) || (b.baseScore ?? -1) - (a.baseScore ?? -1);
      }
      return a.cveId.localeCompare(b.cveId);
    });
    return sorted;
  }, [vulnerabilities, filters, dict.vulns.unassigned]);

  function resetFilters() {
    onFiltersChange({
      search: "",
      severity: "",
      status: "",
      assetName: "",
      responsible: "",
      minScore: "",
      maxScore: "",
      sortBy: "score_desc"
    });
  }

  async function handleFileSelected(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    e.target.value = "";
    if (!file) return;
    setImporting(true);
    setImportReport(null);
    setImportError(null);
    try {
      const text = await file.text();
      const report = await importVulnerabilitiesJson(session, text);
      setImportReport(report);
      await onRefreshAll();
    } catch (err) {
      setImportError(err instanceof Error ? err.message : "Error");
    } finally {
      setImporting(false);
    }
  }

  return (
    <div className="view-stack">
      <section className="panel-card">
        <div className="toolbar-row">
          <div className="toolbar-actions">
            {canMutate && (
              <>
                <button
                  type="button"
                  className="btn btn-primary-inline"
                  onClick={() => setShowCreateModal(true)}
                >
                  {dict.vulns.newBtn}
                </button>
                <button
                  type="button"
                  className="btn btn-secondary"
                  disabled={importing}
                  onClick={() => fileInputRef.current?.click()}
                >
                  {importing ? dict.vulns.importing : dict.vulns.importBtn}
                </button>
                <input
                  ref={fileInputRef}
                  type="file"
                  accept=".json,application/json"
                  style={{ display: "none" }}
                  onChange={handleFileSelected}
                />
              </>
            )}
          </div>

          <div className="toolbar-actions">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => exportVulnerabilitiesCsv(filteredAndSorted)}
            >
              ⬇ {dict.vulns.exportCsv}
            </button>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() =>
                exportVulnerabilitiesHtml(filteredAndSorted, dict.vulns.title)
              }
            >
              🖨 {dict.vulns.exportHtml}
            </button>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => exportVulnerabilitiesJson(filteredAndSorted)}
            >
              ⬇ {dict.vulns.exportJson}
            </button>
          </div>
        </div>

        <div className="filter-grid" role="search">
          <input
            type="search"
            aria-label={dict.vulns.searchPlaceholder}
            placeholder={dict.vulns.searchPlaceholder}
            value={filters.search}
            onChange={(e) => onFiltersChange({ ...filters, search: e.target.value })}
          />
          <select
            aria-label={dict.vulns.allSeverities}
            value={filters.severity}
            onChange={(e) =>
              onFiltersChange({ ...filters, severity: e.target.value as Severity | "" })
            }
          >
            <option value="">{dict.vulns.allSeverities}</option>
            {SEVERITY_ORDER.map((s) => (
              <option key={s} value={s}>
                {dict.severityLabels[s]}
              </option>
            ))}
          </select>
          <select
            aria-label={dict.vulns.allStatuses}
            value={filters.status}
            onChange={(e) =>
              onFiltersChange({
                ...filters,
                status: e.target.value as VulnerabilityStatus | ""
              })
            }
          >
            <option value="">{dict.vulns.allStatuses}</option>
            {STATUS_ORDER.map((st) => (
              <option key={st} value={st}>
                {dict.statusLabels[st]}
              </option>
            ))}
          </select>
          <select
            aria-label={dict.vulns.allAssets}
            value={filters.assetName}
            onChange={(e) => onFiltersChange({ ...filters, assetName: e.target.value })}
          >
            <option value="">{dict.vulns.allAssets}</option>
            {assets.map((a) => (
              <option key={a.id} value={a.name}>
                {a.name}
              </option>
            ))}
          </select>
          <input
            type="text"
            aria-label={dict.vulns.responsiblePlaceholder}
            placeholder={dict.vulns.responsiblePlaceholder}
            value={filters.responsible}
            onChange={(e) => onFiltersChange({ ...filters, responsible: e.target.value })}
          />
          <input
            type="number"
            step="0.1"
            min="0"
            max="10"
            aria-label={dict.vulns.minScore}
            placeholder={dict.vulns.minScore}
            value={filters.minScore}
            onChange={(e) => onFiltersChange({ ...filters, minScore: e.target.value })}
          />
          <input
            type="number"
            step="0.1"
            min="0"
            max="10"
            aria-label={dict.vulns.maxScore}
            placeholder={dict.vulns.maxScore}
            value={filters.maxScore}
            onChange={(e) => onFiltersChange({ ...filters, maxScore: e.target.value })}
          />
          <select
            aria-label={dict.vulns.sortLabel}
            value={filters.sortBy}
            onChange={(e) =>
              onFiltersChange({
                ...filters,
                sortBy: e.target.value as VulnFilterState["sortBy"]
              })
            }
          >
            <option value="score_desc">{dict.vulns.sortScoreDesc}</option>
            <option value="score_asc">{dict.vulns.sortScoreAsc}</option>
            <option value="date_desc">{dict.vulns.sortDateDesc}</option>
            <option value="cve_asc">{dict.vulns.sortCveAsc}</option>
            <option value="status">{dict.vulns.sortStatus}</option>
          </select>
          <button type="button" className="btn btn-secondary btn-sm" onClick={resetFilters}>
            {dict.vulns.clearFilters}
          </button>
        </div>

        <p className="results-counter">
          {dict.vulns.showingCount} <strong>{filteredAndSorted.length}</strong> {dict.vulns.ofCount}{" "}
          <strong>{vulnerabilities.length}</strong>
        </p>

        {bannerSuccess && (
          <div className="alert-success" role="status">
            ✓ {bannerSuccess}
          </div>
        )}
        {importReport && (
          <div className="alert-success" role="status">
            ✓ {dict.vulns.importSuccess}: total={importReport.totalProcessed}, importadas=
            {importReport.importedCount}, duplicadas omitidas={importReport.skippedDuplicates}
          </div>
        )}
        {importError && (
          <div className="alert-error" role="alert">
            ⚠ {importError}
          </div>
        )}
      </section>

      {loading && vulnerabilities.length === 0 ? (
        <div className="status-box" role="status">
          {dict.vulns.loading}
        </div>
      ) : error ? (
        <div className="alert-error" role="alert">
          ⚠ {error}
        </div>
      ) : filteredAndSorted.length === 0 ? (
        <div className="status-box">{dict.vulns.empty}</div>
      ) : (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>{dict.vulns.colCve}</th>
                <th>{dict.vulns.colTitle}</th>
                <th>{dict.vulns.colSeverity}</th>
                <th>{dict.vulns.colStatus}</th>
                <th>{dict.vulns.colAssets}</th>
                <th>{dict.vulns.colResponsible}</th>
                <th>{dict.vulns.colDates}</th>
                <th>{dict.vulns.colAction}</th>
              </tr>
            </thead>
            <tbody>
              {filteredAndSorted.map((v) => (
                <tr
                  key={v.id}
                  className="clickable-row"
                  onClick={() => setSelectedVulnId(v.id)}
                >
                  <td className="mono">{v.cveId}</td>
                  <td>
                    <strong>{v.title}</strong>
                  </td>
                  <td>
                    <SeverityBadge
                      severity={v.severity}
                      score={v.baseScore}
                      lang={lang}
                      showReading
                    />
                  </td>
                  <td>
                    <StatusPill status={v.status} lang={lang} />
                  </td>
                  <td>{v.affectedAssets.join(", ") || "—"}</td>
                  <td>{v.assignedToUsername || dict.vulns.unassigned}</td>
                  <td className="mono-sm">
                    <div>{v.reportedDate || "—"}</div>
                    {v.targetResolutionDate && (
                      <div className="muted-text">→ {v.targetResolutionDate}</div>
                    )}
                  </td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={(e) => {
                        e.stopPropagation();
                        setSelectedVulnId(v.id);
                      }}
                    >
                      {dict.vulns.viewDetail}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedVulnId != null && (
        <VulnerabilityDetailModal
          session={session}
          lang={lang}
          vulnerabilityId={selectedVulnId}
          onClose={() => setSelectedVulnId(null)}
          onUpdated={onRefreshAll}
        />
      )}

      {showCreateModal && (
        <VulnerabilityFormModal
          session={session}
          lang={lang}
          assets={assets}
          onClose={() => setShowCreateModal(false)}
          onCreated={async () => {
            setBannerSuccess(dict.vulns.createdSuccess);
            await onRefreshAll();
          }}
        />
      )}
    </div>
  );
}
