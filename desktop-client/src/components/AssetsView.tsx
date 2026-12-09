import React, { useEffect, useMemo, useState } from "react";
import { createAsset, updateAsset } from "../api";
import { t } from "../i18n";
import {
  AssetItem,
  AssetStatus,
  AuthSession,
  Environment,
  Language,
  TicProviderItem
} from "../types";

interface AssetsViewProps {
  session: AuthSession;
  lang: Language;
  assets: AssetItem[];
  providers: TicProviderItem[];
  loading: boolean;
  error: string | null;
  onRefreshAll: () => Promise<void>;
}

const ENVIRONMENTS: Environment[] = ["PRODUCCION", "PREPRODUCCION", "DESARROLLO"];
const ASSET_STATUSES: AssetStatus[] = ["ACTIVO", "MANTENIMIENTO", "INACTIVO"];

export function AssetsView({
  session,
  lang,
  assets,
  providers,
  loading,
  error,
  onRefreshAll
}: AssetsViewProps) {
  const dict = t(lang);
  const canMutate = session.role === "ADMIN" || session.role === "ANALYST";

  const [envFilter, setEnvFilter] = useState<string>("");
  const [statusFilter, setStatusFilter] = useState<string>("");
  const [editing, setEditing] = useState<AssetItem | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const [name, setName] = useState("");
  const [type, setType] = useState("API");
  const [environment, setEnvironment] = useState<Environment>("PRODUCCION");
  const [manager, setManager] = useState("");
  const [status, setStatus] = useState<AssetStatus>("ACTIVO");
  const [providerId, setProviderId] = useState<string>("");
  const [description, setDescription] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") setShowForm(false);
    }
    if (showForm) {
      window.addEventListener("keydown", onKey);
      return () => window.removeEventListener("keydown", onKey);
    }
  }, [showForm]);

  const filtered = useMemo(() => {
    return assets.filter((a) => {
      if (envFilter && a.environment !== envFilter) return false;
      if (statusFilter && a.status !== statusFilter) return false;
      return true;
    });
  }, [assets, envFilter, statusFilter]);

  function openCreate() {
    setEditing(null);
    setName("");
    setType("API");
    setEnvironment("PRODUCCION");
    setManager("");
    setStatus("ACTIVO");
    setProviderId("");
    setDescription("");
    setActionError(null);
    setShowForm(true);
  }

  function openEdit(asset: AssetItem) {
    setEditing(asset);
    setName(asset.name);
    setType(asset.type);
    setEnvironment((asset.environment as Environment) || "PRODUCCION");
    setManager(asset.manager);
    setStatus((asset.status as AssetStatus) || "ACTIVO");
    setProviderId(asset.providerId != null ? String(asset.providerId) : "");
    setDescription(asset.description || "");
    setActionError(null);
    setShowForm(true);
  }

  async function handleSave(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setActionError(null);
    setFeedback(null);
    try {
      const payload = {
        name: name.trim(),
        type: type.trim(),
        environment,
        manager: manager.trim(),
        status,
        providerId: providerId ? Number(providerId) : null,
        description: description.trim() || null
      };
      if (editing) {
        await updateAsset(session, editing.id, payload);
      } else {
        await createAsset(session, payload);
      }
      setShowForm(false);
      setFeedback(dict.assets.savedSuccess);
      await onRefreshAll();
    } catch (err) {
      setActionError(err instanceof Error ? err.message : "Error");
    } finally {
      setSaving(false);
    }
  }

  async function handleToggleStatus(asset: AssetItem) {
    const nextStatus: AssetStatus = asset.status === "INACTIVO" ? "ACTIVO" : "INACTIVO";
    setActionError(null);
    setFeedback(null);
    try {
      await updateAsset(session, asset.id, {
        name: asset.name,
        type: asset.type,
        environment: (asset.environment as Environment) || "PRODUCCION",
        manager: asset.manager,
        status: nextStatus,
        providerId: asset.providerId ?? null,
        description: asset.description ?? null
      });
      setFeedback(dict.assets.savedSuccess);
      await onRefreshAll();
    } catch (err) {
      setActionError(err instanceof Error ? err.message : "Error");
    }
  }

  return (
    <div className="view-stack">
      <section className="panel-card">
        <div className="toolbar-row">
          <div className="toolbar-actions">
            {canMutate && (
              <button type="button" className="btn btn-primary-inline" onClick={openCreate}>
                {dict.assets.newBtn}
              </button>
            )}
            <select
              aria-label={dict.assets.allEnvs}
              value={envFilter}
              onChange={(e) => setEnvFilter(e.target.value)}
            >
              <option value="">{dict.assets.allEnvs}</option>
              {ENVIRONMENTS.map((env) => (
                <option key={env} value={env}>
                  {env}
                </option>
              ))}
            </select>
            <select
              aria-label={dict.assets.allStatuses}
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="">{dict.assets.allStatuses}</option>
              {ASSET_STATUSES.map((st) => (
                <option key={st} value={st}>
                  {st}
                </option>
              ))}
            </select>
          </div>
        </div>
        {feedback && (
          <div className="alert-success" role="status">
            ✓ {feedback}
          </div>
        )}
        {actionError && !showForm && (
          <div className="alert-error" role="alert">
            ⚠ {actionError}
          </div>
        )}
      </section>

      {loading && assets.length === 0 ? (
        <div className="status-box" role="status">
          {dict.app.loading}
        </div>
      ) : error ? (
        <div className="alert-error" role="alert">
          ⚠ {error}
        </div>
      ) : filtered.length === 0 ? (
        <div className="status-box">{dict.assets.empty}</div>
      ) : (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>{dict.assets.colName}</th>
                <th>{dict.assets.colType}</th>
                <th>{dict.assets.colEnv}</th>
                <th>{dict.assets.colManager}</th>
                <th>{dict.assets.colStatus}</th>
                <th>{dict.assets.colProvider}</th>
                {canMutate && <th>{dict.assets.colActions}</th>}
              </tr>
            </thead>
            <tbody>
              {filtered.map((a) => (
                <tr key={a.id}>
                  <td>
                    <strong>{a.name}</strong>
                    {a.description && <div className="muted-text">{a.description}</div>}
                  </td>
                  <td className="mono">{a.type}</td>
                  <td>{a.environment}</td>
                  <td>{a.manager}</td>
                  <td>
                    <span
                      className={
                        a.status === "ACTIVO"
                          ? "badge badge-ok"
                          : a.status === "MANTENIMIENTO"
                            ? "badge badge-medium"
                            : "badge badge-critical"
                      }
                    >
                      {a.status}
                    </span>
                  </td>
                  <td>{a.providerName || dict.assets.noProvider}</td>
                  {canMutate && (
                    <td>
                      <div className="toolbar-actions">
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => openEdit(a)}
                        >
                          {dict.assets.editBtn}
                        </button>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => void handleToggleStatus(a)}
                        >
                          {a.status === "INACTIVO"
                            ? dict.assets.activateBtn
                            : dict.assets.deactivateBtn}
                        </button>
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showForm && (
        <div
          className="modal-backdrop"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowForm(false);
          }}
        >
          <div className="modal-dialog" role="dialog" aria-modal="true" aria-labelledby="asset-modal-h">
            <div className="modal-header">
              <h2 id="asset-modal-h">
                {editing ? dict.assets.editTitle : dict.assets.createTitle}
              </h2>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowForm(false)}
              >
                ✕ {dict.app.close}
              </button>
            </div>
            <form className="modal-body" onSubmit={handleSave}>
              {actionError && (
                <div className="alert-error" role="alert" style={{ marginBottom: "1rem" }}>
                  ⚠ {actionError}
                </div>
              )}
              <div className="field">
                <label htmlFor="asset-name">{dict.assets.nameField}</label>
                <input
                  id="asset-name"
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                />
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="asset-type">{dict.assets.typeField}</label>
                  <input
                    id="asset-type"
                    type="text"
                    required
                    value={type}
                    onChange={(e) => setType(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="asset-env">{dict.assets.envField}</label>
                  <select
                    id="asset-env"
                    value={environment}
                    onChange={(e) => setEnvironment(e.target.value as Environment)}
                  >
                    {ENVIRONMENTS.map((env) => (
                      <option key={env} value={env}>
                        {env}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="asset-mgr">{dict.assets.managerField}</label>
                  <input
                    id="asset-mgr"
                    type="text"
                    required
                    value={manager}
                    onChange={(e) => setManager(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="asset-st">{dict.assets.statusField}</label>
                  <select
                    id="asset-st"
                    value={status}
                    onChange={(e) => setStatus(e.target.value as AssetStatus)}
                  >
                    {ASSET_STATUSES.map((st) => (
                      <option key={st} value={st}>
                        {st}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="field">
                <label htmlFor="asset-prov">{dict.assets.providerField}</label>
                <select
                  id="asset-prov"
                  value={providerId}
                  onChange={(e) => setProviderId(e.target.value)}
                >
                  <option value="">{dict.assets.noProvider}</option>
                  {providers.map((p) => (
                    <option key={p.id} value={String(p.id)}>
                      {p.name} ({p.criticality})
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="asset-desc">{dict.assets.descField}</label>
                <textarea
                  id="asset-desc"
                  rows={3}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                />
              </div>
              <div className="form-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowForm(false)}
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
