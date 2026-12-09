import React, { useEffect, useState } from "react";
import { createProvider, fetchProviderReport, updateProvider } from "../api";
import { t } from "../i18n";
import {
  AuthSession,
  Criticality,
  Language,
  ProviderReport,
  TicProviderItem
} from "../types";
import { exportProviderReportHtml } from "../utils/cvss";
import { SeverityBadge, StatusPill } from "./SeverityBadge";

interface ProvidersViewProps {
  session: AuthSession;
  lang: Language;
  providers: TicProviderItem[];
  loading: boolean;
  error: string | null;
  onRefreshAll: () => Promise<void>;
}

const CRITICALITIES: Criticality[] = ["BAJA", "MEDIA", "ALTA", "CRITICA"];

export function ProvidersView({
  session,
  lang,
  providers,
  loading,
  error,
  onRefreshAll
}: ProvidersViewProps) {
  const dict = t(lang);
  const isAdmin = session.role === "ADMIN";

  const [report, setReport] = useState<ProviderReport | null>(null);
  const [reportLoading, setReportLoading] = useState(false);
  const [reportError, setReportError] = useState<string | null>(null);
  const [showReportModal, setShowReportModal] = useState(false);

  const [showFormModal, setShowFormModal] = useState(false);
  const [editing, setEditing] = useState<TicProviderItem | null>(null);
  const [name, setName] = useState("");
  const [serviceProvided, setServiceProvided] = useState("");
  const [criticality, setCriticality] = useState<Criticality>("ALTA");
  const [contractRef, setContractRef] = useState("");
  const [contractStartDate, setContractStartDate] = useState("");
  const [contractReviewDate, setContractReviewDate] = useState("");
  const [contactName, setContactName] = useState("");
  const [contactEmail, setContactEmail] = useState("");
  const [contactPhone, setContactPhone] = useState("");
  const [isActive, setIsActive] = useState(true);

  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);

  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") {
        setShowReportModal(false);
        setShowFormModal(false);
      }
    }
    if (showReportModal || showFormModal) {
      window.addEventListener("keydown", onKey);
      return () => window.removeEventListener("keydown", onKey);
    }
  }, [showReportModal, showFormModal]);

  async function openReport(providerId: number) {
    setShowReportModal(true);
    setReport(null);
    setReportLoading(true);
    setReportError(null);
    try {
      const data = await fetchProviderReport(session, providerId);
      setReport(data);
    } catch (err) {
      setReportError(err instanceof Error ? err.message : "Error");
    } finally {
      setReportLoading(false);
    }
  }

  function openCreate() {
    setEditing(null);
    setName("");
    setServiceProvided("");
    setCriticality("ALTA");
    setContractRef("");
    setContractStartDate("");
    setContractReviewDate(new Date().toISOString().slice(0, 10));
    setContactName("");
    setContactEmail("");
    setContactPhone("");
    setIsActive(true);
    setFormError(null);
    setShowFormModal(true);
  }

  function openEdit(p: TicProviderItem) {
    setEditing(p);
    setName(p.name);
    setServiceProvided(p.serviceProvided);
    setCriticality((p.criticality as Criticality) || "ALTA");
    setContractRef(p.contractRef || "");
    setContractStartDate(p.contractStartDate || "");
    setContractReviewDate(p.contractReviewDate);
    setContactName(p.contactName || "");
    setContactEmail(p.contactEmail || "");
    setContactPhone(p.contactPhone || "");
    setIsActive(p.isActive);
    setFormError(null);
    setShowFormModal(true);
  }

  async function handleSave(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setFormError(null);
    setFeedback(null);
    try {
      const payload = {
        name: name.trim(),
        serviceProvided: serviceProvided.trim(),
        criticality,
        contractRef: contractRef.trim() || null,
        contractStartDate: contractStartDate || null,
        contractReviewDate,
        contactName: contactName.trim() || null,
        contactEmail: contactEmail.trim() || null,
        contactPhone: contactPhone.trim() || null,
        isActive
      };
      if (editing) {
        await updateProvider(session, editing.id, payload);
      } else {
        await createProvider(session, payload);
      }
      setShowFormModal(false);
      setFeedback(dict.providers.savedSuccess);
      await onRefreshAll();
    } catch (err) {
      setFormError(err instanceof Error ? err.message : "Error");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="view-stack">
      {(isAdmin || feedback) && (
        <section className="panel-card">
          {isAdmin && (
            <div className="toolbar-row">
              <button type="button" className="btn btn-primary-inline" onClick={openCreate}>
                {dict.providers.newBtn}
              </button>
            </div>
          )}
          {feedback && (
            <div className="alert-success" role="status">
              ✓ {feedback}
            </div>
          )}
        </section>
      )}

      {loading && providers.length === 0 ? (
        <div className="status-box" role="status">
          {dict.app.loading}
        </div>
      ) : error ? (
        <div className="alert-error" role="alert">
          ⚠ {error}
        </div>
      ) : providers.length === 0 ? (
        <div className="status-box">{dict.providers.empty}</div>
      ) : (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>{dict.providers.colProvider}</th>
                <th>{dict.providers.colService}</th>
                <th>{dict.providers.colCriticality}</th>
                <th>{dict.providers.colReview}</th>
                <th>{dict.providers.colDora}</th>
                <th>{dict.providers.colAssets}</th>
                <th>{dict.providers.colActions}</th>
              </tr>
            </thead>
            <tbody>
              {providers.map((p) => (
                <tr key={p.id}>
                  <td>
                    <strong>{p.name}</strong>
                    {p.contractRef && <div className="muted-text">{p.contractRef}</div>}
                  </td>
                  <td>{p.serviceProvided}</td>
                  <td>{p.criticality}</td>
                  <td className="mono">{p.contractReviewDate}</td>
                  <td>
                    {p.doraStatus === "EN_RIESGO" ? (
                      <div>
                        <span className="badge badge-critical">⚠ {dict.providers.atRisk}</span>
                        {p.riskReasons.length > 0 && (
                          <div className="muted-text" style={{ marginTop: "0.3rem" }}>
                            {p.riskReasons.join(" · ")}
                          </div>
                        )}
                      </div>
                    ) : (
                      <span className="badge badge-ok">✓ {dict.providers.compliant}</span>
                    )}
                  </td>
                  <td>{p.assets.map((a) => a.name).join(", ") || "—"}</td>
                  <td>
                    <div className="toolbar-actions">
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => void openReport(p.id)}
                      >
                        {dict.providers.reportBtn}
                      </button>
                      {isAdmin && (
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => openEdit(p)}
                        >
                          {dict.providers.editBtn}
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showReportModal && (
        <div
          className="modal-backdrop"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowReportModal(false);
          }}
        >
          <div className="modal-dialog modal-wide" role="dialog" aria-modal="true" aria-labelledby="prov-report-h">
            <div className="modal-header">
              <h2 id="prov-report-h">{dict.providers.reportTitle}</h2>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowReportModal(false)}
              >
                ✕ {dict.app.close}
              </button>
            </div>
            <div className="modal-body">
              {reportLoading ? (
                <div className="status-box" role="status">
                  {dict.app.loading}
                </div>
              ) : reportError ? (
                <div className="alert-error" role="alert">
                  ⚠ {reportError}
                </div>
              ) : report ? (
                <div className="detail-stack">
                  <div className="detail-card">
                    <div className="section-head">
                      <div>
                        <h3>{report.providerName}</h3>
                        <p className="muted-text">
                          {dict.providers.colCriticality}: <strong>{report.criticality}</strong> ·{" "}
                          {dict.providers.colReview}:{" "}
                          <span className="mono">{report.contractReviewDate}</span>
                        </p>
                      </div>
                      <div className="toolbar-actions">
                        <span
                          className={
                            report.doraStatus === "EN_RIESGO"
                              ? "badge badge-critical"
                              : "badge badge-ok"
                          }
                        >
                          {report.doraStatus === "EN_RIESGO"
                            ? `⚠ ${dict.providers.atRisk}`
                            : `✓ ${dict.providers.compliant}`}
                        </span>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => exportProviderReportHtml(report)}
                        >
                          🖨 {dict.providers.exportReportHtml}
                        </button>
                      </div>
                    </div>
                    <div style={{ marginTop: "0.75rem" }}>
                      <strong>{dict.providers.riskReasonsTitle}:</strong>
                      {report.riskReasons.length === 0 ? (
                        <p className="muted-text">{dict.providers.noRisks}</p>
                      ) : (
                        <ul className="risk-list">
                          {report.riskReasons.map((r, i) => (
                            <li key={i}>{r}</li>
                          ))}
                        </ul>
                      )}
                    </div>
                  </div>

                  <div className="detail-card">
                    <h3>
                      {dict.providers.pendingVulnsTitle} ({report.pendingVulnerabilities.length})
                    </h3>
                    {report.pendingVulnerabilities.length === 0 ? (
                      <p className="muted-text">{dict.providers.noPendingVulns}</p>
                    ) : (
                      <table className="data-table" style={{ marginTop: "0.75rem" }}>
                        <thead>
                          <tr>
                            <th>{dict.vulns.colCve}</th>
                            <th>{dict.vulns.colTitle}</th>
                            <th>{dict.vulns.colSeverity}</th>
                            <th>{dict.vulns.colStatus}</th>
                            <th>{dict.vulns.colAssets}</th>
                          </tr>
                        </thead>
                        <tbody>
                          {report.pendingVulnerabilities.map((pv) => (
                            <tr key={pv.id}>
                              <td className="mono">{pv.cveId}</td>
                              <td>{pv.title}</td>
                              <td>
                                <SeverityBadge
                                  severity={pv.severity}
                                  score={pv.baseScore}
                                  lang={lang}
                                />
                              </td>
                              <td>
                                <StatusPill status={pv.status} lang={lang} />
                              </td>
                              <td>{pv.affectedAssetNames.join(", ") || "—"}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    )}
                  </div>
                </div>
              ) : null}
            </div>
          </div>
        </div>
      )}

      {showFormModal && isAdmin && (
        <div
          className="modal-backdrop"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowFormModal(false);
          }}
        >
          <div className="modal-dialog modal-wide" role="dialog" aria-modal="true" aria-labelledby="prov-form-h">
            <div className="modal-header">
              <h2 id="prov-form-h">
                {editing ? dict.providers.editTitle : dict.providers.createTitle}
              </h2>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowFormModal(false)}
              >
                ✕ {dict.app.close}
              </button>
            </div>
            <form className="modal-body" onSubmit={handleSave}>
              {formError && (
                <div className="alert-error" role="alert" style={{ marginBottom: "1rem" }}>
                  ⚠ {formError}
                </div>
              )}
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="prov-name">{dict.providers.nameField}</label>
                  <input
                    id="prov-name"
                    type="text"
                    required
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="prov-crit">{dict.providers.criticalityField}</label>
                  <select
                    id="prov-crit"
                    value={criticality}
                    onChange={(e) => setCriticality(e.target.value as Criticality)}
                  >
                    {CRITICALITIES.map((c) => (
                      <option key={c} value={c}>
                        {c}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="field">
                <label htmlFor="prov-service">{dict.providers.serviceField}</label>
                <input
                  id="prov-service"
                  type="text"
                  required
                  value={serviceProvided}
                  onChange={(e) => setServiceProvided(e.target.value)}
                />
              </div>
              <div className="form-grid-3">
                <div className="field">
                  <label htmlFor="prov-ref">{dict.providers.contractRefField}</label>
                  <input
                    id="prov-ref"
                    type="text"
                    value={contractRef}
                    onChange={(e) => setContractRef(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="prov-start">{dict.providers.contractStartField}</label>
                  <input
                    id="prov-start"
                    type="date"
                    value={contractStartDate}
                    onChange={(e) => setContractStartDate(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="prov-rev">{dict.providers.contractReviewField}</label>
                  <input
                    id="prov-rev"
                    type="date"
                    required
                    value={contractReviewDate}
                    onChange={(e) => setContractReviewDate(e.target.value)}
                  />
                </div>
              </div>
              <div className="form-grid-3">
                <div className="field">
                  <label htmlFor="prov-cname">{dict.providers.contactNameField}</label>
                  <input
                    id="prov-cname"
                    type="text"
                    value={contactName}
                    onChange={(e) => setContactName(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="prov-cemail">{dict.providers.contactEmailField}</label>
                  <input
                    id="prov-cemail"
                    type="email"
                    value={contactEmail}
                    onChange={(e) => setContactEmail(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="prov-cphone">{dict.providers.contactPhoneField}</label>
                  <input
                    id="prov-cphone"
                    type="text"
                    value={contactPhone}
                    onChange={(e) => setContactPhone(e.target.value)}
                  />
                </div>
              </div>
              <label className="checkbox-item" style={{ marginTop: "1rem" }}>
                <input
                  type="checkbox"
                  checked={isActive}
                  onChange={(e) => setIsActive(e.target.checked)}
                />
                <span>{dict.providers.activeField}</span>
              </label>
              <div className="form-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowFormModal(false)}
                >
                  {dict.app.cancel}
                </button>
                <button type="submit" className="btn btn-primary-inline" disabled={saving}>
                  {saving ? dict.app.saving : dict.app.save}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
