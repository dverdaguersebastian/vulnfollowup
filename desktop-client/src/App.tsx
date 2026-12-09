import React, { useEffect, useState } from "react";
import {
  AuthSession,
  TicProviderItem,
  UserRole,
  VulnerabilityItem,
  fetchProviders,
  fetchVulnerabilities,
  loginAgainstApi
} from "./api";

const DEMO_ACCOUNTS: { label: string; user: string; pass: string; role: UserRole }[] = [
  { label: "Demo ADMIN", user: "admin_demo", pass: "Admin1234!", role: "ADMIN" },
  { label: "Demo ANALYST", user: "analyst_demo", pass: "Analyst1234!", role: "ANALYST" },
  { label: "Demo VIEWER", user: "viewer_demo", pass: "Viewer1234!", role: "VIEWER" }
];

function severityBadge(sev?: string | null, score?: number | null) {
  const s = (sev || "MEDIA").toUpperCase();
  const suffix = score != null ? ` ${score.toFixed(1)}` : "";
  if (s === "CRITICA") return <span className="badge badge-critical">▲ CRÍTICA{suffix}</span>;
  if (s === "ALTA") return <span className="badge badge-high">◆ ALTA{suffix}</span>;
  if (s === "BAJA" || s === "NINGUNA") return <span className="badge badge-ok">✓ {s}{suffix}</span>;
  return <span className="badge badge-medium">● {s}{suffix}</span>;
}

export function App() {
  const [baseUrl, setBaseUrl] = useState(import.meta.env.VITE_API_URL || "https://localhost:8443");
  const [username, setUsername] = useState("analyst_demo");
  const [password, setPassword] = useState("Analyst1234!");
  const [hintRole, setHintRole] = useState<UserRole>("ANALYST");
  const [authError, setAuthError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const [session, setSession] = useState<AuthSession | null>(null);
  const [activeTab, setActiveTab] = useState<"vulnerabilities" | "providers">("vulnerabilities");

  const [vulns, setVulns] = useState<VulnerabilityItem[]>([]);
  const [vulnLoading, setVulnLoading] = useState(false);
  const [vulnError, setVulnError] = useState<string | null>(null);

  const [providers, setProviders] = useState<TicProviderItem[]>([]);
  const [provLoading, setProvLoading] = useState(false);
  const [provError, setProvError] = useState<string | null>(null);

  async function loadLists(current: AuthSession) {
    setVulnLoading(true);
    setVulnError(null);
    fetchVulnerabilities(current)
      .then(setVulns)
      .catch((e: Error) => setVulnError(e.message))
      .finally(() => setVulnLoading(false));

    setProvLoading(true);
    setProvError(null);
    fetchProviders(current)
      .then(setProviders)
      .catch((e: Error) => setProvError(e.message))
      .finally(() => setProvLoading(false));
  }

  useEffect(() => {
    if (session) {
      void loadLists(session);
    }
  }, [session]);

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault();
    setAuthError(null);
    setSubmitting(true);
    try {
      const next = await loginAgainstApi(baseUrl, username, password, hintRole);
      setSession(next);
    } catch (err) {
      setAuthError(err instanceof Error ? err.message : "Error desconocido de conexión");
    } finally {
      setSubmitting(false);
    }
  }

  if (!session) {
    return (
      <div className="login-shell">
        <aside className="brand-panel">
          <span className="eyebrow">Reglamento (UE) 2022/2554 · DORA</span>
          <h1>VulnFollowUp — Resiliencia Operativa Digital</h1>
          <p>
            Gestión defensiva de vulnerabilidades CVSS v3.1/v4.0, activos críticos y proveedores TIC
            sobre canal cifrado HTTPS/TLS con control RBAC por roles.
          </p>
        </aside>

        <main className="login-main">
          <form className="card" onSubmit={handleLogin} aria-labelledby="login-heading">
            <h2 id="login-heading">Iniciar sesión en VulnFollowUp</h2>
            <p style={{ color: "#475569", fontSize: "0.9rem", marginTop: "0.35rem" }}>
              Acceso autenticado contra el backend Spring Boot (HTTPS/TLS).
            </p>

            <div className="field">
              <label htmlFor="api-url">URL Backend HTTPS (o / para proxy local Vite) *</label>
              <input
                id="api-url"
                type="text"
                required
                value={baseUrl}
                onChange={(e) => setBaseUrl(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="username">Usuario *</label>
              <input
                id="username"
                type="text"
                autoComplete="username"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="password">Contraseña *</label>
              <input
                id="password"
                type="password"
                autoComplete="current-password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>

            <div className="role-presets" role="group" aria-label="Cuentas de demostración RBAC">
              {DEMO_ACCOUNTS.map((acc) => (
                <button
                  key={acc.role}
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => {
                    setUsername(acc.user);
                    setPassword(acc.pass);
                    setHintRole(acc.role);
                  }}
                >
                  {acc.label}
                </button>
              ))}
            </div>

            {authError && (
              <div className="alert-error" role="alert">
                ⚠ {authError}
              </div>
            )}

            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? "Verificando conexión HTTPS..." : "Entrar al panel seguro →"}
            </button>
          </form>
        </main>
      </div>
    );
  }

  return (
    <div className="app-layout">
      <nav className="sidebar" aria-label="Navegación principal">
        <div style={{ padding: "0.5rem 0.5rem 1rem" }}>
          <strong style={{ fontSize: "1.05rem" }}>VULNFOLLOWUP</strong>
          <div style={{ color: "#94a3b8", fontSize: "0.8rem" }}>{session.baseUrl || "Proxy HTTPS (/api)"}</div>
        </div>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "vulnerabilities" ? "page" : undefined}
          onClick={() => setActiveTab("vulnerabilities")}
        >
          🛡 Vulnerabilidades ({vulns.length})
        </button>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "providers" ? "page" : undefined}
          onClick={() => setActiveTab("providers")}
        >
          🏢 Proveedores TIC ({providers.length})
        </button>

        <button
          type="button"
          className="nav-btn"
          style={{ marginTop: "auto" }}
          onClick={() => setSession(null)}
        >
          🔐 Cerrar sesión
        </button>
      </nav>

      <main className="content">
        <header className="topbar">
          <div>
            <h1 style={{ fontSize: "1.5rem" }}>
              {activeTab === "vulnerabilities"
                ? "Listado Inicial de Vulnerabilidades"
                : "Proveedores TIC y Cumplimiento DORA (SGE)"}
            </h1>
            <p style={{ color: "#475569", fontSize: "0.9rem" }}>
              Sesión activa: <strong>{session.username}</strong>{" "}
              {session.role === "VIEWER" && "· Modo de solo lectura (CU5)"}
            </p>
          </div>
          <div style={{ display: "flex", gap: "0.6rem", alignItems: "center" }}>
            <span className="badge badge-role">ROL: {session.role}</span>
            <button type="button" className="btn btn-secondary" onClick={() => void loadLists(session)}>
              ↻ Recargar datos
            </button>
          </div>
        </header>

        {activeTab === "vulnerabilities" ? (
          vulnLoading ? (
            <div className="status-box" role="status">Cargando catálogo de vulnerabilidades desde la API...</div>
          ) : vulnError ? (
            <div className="alert-error" role="alert">
              ⚠ {vulnError}
            </div>
          ) : vulns.length === 0 ? (
            <div className="status-box">No hay vulnerabilidades registradas actualmente.</div>
          ) : (
            <table className="data-table">
              <thead>
                <tr>
                  <th>CVE / Código</th>
                  <th>Título</th>
                  <th>Severidad CVSS</th>
                  <th>Estado</th>
                  <th>Activos afectados</th>
                </tr>
              </thead>
              <tbody>
                {vulns.map((v) => (
                  <tr key={v.id}>
                    <td className="mono">{v.cveId}</td>
                    <td><strong>{v.title}</strong></td>
                    <td>{severityBadge(v.severity, v.baseScore)}</td>
                    <td>{v.status}</td>
                    <td>{v.affectedAssets?.join(", ") || "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )
        ) : provLoading ? (
          <div className="status-box" role="status">Consultando proveedores TIC y estado DORA...</div>
        ) : provError ? (
          <div className="alert-error" role="alert">⚠ {provError}</div>
        ) : providers.length === 0 ? (
          <div className="status-box">No hay proveedores TIC registrados.</div>
        ) : (
          <table className="data-table">
            <thead>
              <tr>
                <th>Proveedor TIC</th>
                <th>Servicio</th>
                <th>Criticidad</th>
                <th>Revisión Contrato</th>
                <th>Estado DORA</th>
                <th>Activos</th>
              </tr>
            </thead>
            <tbody>
              {providers.map((p) => (
                <tr key={p.id}>
                  <td><strong>{p.name}</strong></td>
                  <td>{p.serviceProvided}</td>
                  <td>{p.criticality}</td>
                  <td className="mono">{p.contractReviewDate}</td>
                  <td>
                    {p.doraStatus === "EN_RIESGO" ? (
                      <span className="badge badge-critical" title={p.riskReasons.join("; ")}>
                        ⚠ EN_RIESGO
                      </span>
                    ) : (
                      <span className="badge badge-ok">✓ CONFORME</span>
                    )}
                  </td>
                  <td>{p.assets.map((a) => a.name).join(", ") || "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </main>
    </div>
  );
}
