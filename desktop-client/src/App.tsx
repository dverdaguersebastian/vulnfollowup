import React, { useEffect, useState } from "react";
import {
  AssetItem,
  AuthSession,
  DashboardSummary,
  TicProviderItem,
  UserRole,
  VulnerabilityItem,
  fetchAssets,
  fetchDashboardSummary,
  fetchProviders,
  fetchVulnerabilities,
  loginAgainstApi
} from "./api";
import { AssetsView } from "./components/AssetsView";
import { DashboardView } from "./components/DashboardView";
import { ProvidersView } from "./components/ProvidersView";
import { VulnerabilitiesView, VulnFilterState } from "./components/VulnerabilitiesView";
import { t } from "./i18n";
import { Language, Severity, VulnerabilityStatus } from "./types";

type ActiveTab = "dashboard" | "vulnerabilities" | "assets" | "providers";

const DEMO_ACCOUNTS: { label: string; user: string; pass: string; role: UserRole }[] = [
  { label: "Demo ADMIN", user: "admin_demo", pass: "Admin1234!", role: "ADMIN" },
  { label: "Demo ANALYST", user: "analyst_demo", pass: "Analyst1234!", role: "ANALYST" },
  { label: "Demo VIEWER", user: "viewer_demo", pass: "Viewer1234!", role: "VIEWER" }
];

const INITIAL_FILTERS: VulnFilterState = {
  search: "",
  severity: "",
  status: "",
  assetName: "",
  responsible: "",
  minScore: "",
  maxScore: "",
  sortBy: "score_desc"
};

export function App() {
  const [lang, setLang] = useState<Language>("es");
  const dict = t(lang);

  const [baseUrl, setBaseUrl] = useState(
    import.meta.env.VITE_API_URL || "https://localhost:8443"
  );
  const [username, setUsername] = useState("analyst_demo");
  const [password, setPassword] = useState("Analyst1234!");
  const [hintRole, setHintRole] = useState<UserRole>("ANALYST");
  const [authError, setAuthError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const [session, setSession] = useState<AuthSession | null>(null);
  const [activeTab, setActiveTab] = useState<ActiveTab>("dashboard");
  const [vulnFilters, setVulnFilters] = useState<VulnFilterState>(INITIAL_FILTERS);

  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [dashLoading, setDashLoading] = useState(false);
  const [dashError, setDashError] = useState<string | null>(null);

  const [vulns, setVulns] = useState<VulnerabilityItem[]>([]);
  const [vulnLoading, setVulnLoading] = useState(false);
  const [vulnError, setVulnError] = useState<string | null>(null);

  const [assets, setAssets] = useState<AssetItem[]>([]);
  const [assetsLoading, setAssetsLoading] = useState(false);
  const [assetsError, setAssetsError] = useState<string | null>(null);

  const [providers, setProviders] = useState<TicProviderItem[]>([]);
  const [provLoading, setProvLoading] = useState(false);
  const [provError, setProvError] = useState<string | null>(null);

  async function loadAll(current: AuthSession) {
    setDashLoading(true);
    setDashError(null);
    setVulnLoading(true);
    setVulnError(null);
    setAssetsLoading(true);
    setAssetsError(null);
    setProvLoading(true);
    setProvError(null);

    await Promise.all([
      fetchDashboardSummary(current)
        .then(setSummary)
        .catch((e: Error) => setDashError(e.message))
        .finally(() => setDashLoading(false)),
      fetchVulnerabilities(current)
        .then(setVulns)
        .catch((e: Error) => setVulnError(e.message))
        .finally(() => setVulnLoading(false)),
      fetchAssets(current)
        .then(setAssets)
        .catch((e: Error) => setAssetsError(e.message))
        .finally(() => setAssetsLoading(false)),
      fetchProviders(current)
        .then(setProviders)
        .catch((e: Error) => setProvError(e.message))
        .finally(() => setProvLoading(false))
    ]);
  }

  useEffect(() => {
    if (session) {
      void loadAll(session);
    }
  }, [session]);

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault();
    setAuthError(null);
    setSubmitting(true);
    try {
      const next = await loginAgainstApi(baseUrl, username, password, hintRole);
      setSession(next);
      setActiveTab("dashboard");
    } catch (err) {
      setAuthError(err instanceof Error ? err.message : "Error desconocido de conexión");
    } finally {
      setSubmitting(false);
    }
  }

  function handleFilterFromDashboard(patch: {
    severity?: Severity;
    status?: VulnerabilityStatus;
  }) {
    setVulnFilters({
      ...INITIAL_FILTERS,
      severity: patch.severity ?? "",
      status: patch.status ?? ""
    });
    setActiveTab("vulnerabilities");
  }

  const langToggle = (
    <div className="lang-switch" role="group" aria-label={dict.app.langLabel}>
      <button
        type="button"
        className={`lang-btn ${lang === "es" ? "active" : ""}`}
        onClick={() => setLang("es")}
      >
        ES
      </button>
      <button
        type="button"
        className={`lang-btn ${lang === "en" ? "active" : ""}`}
        onClick={() => setLang("en")}
      >
        EN
      </button>
    </div>
  );

  if (!session) {
    return (
      <div className="login-shell">
        <aside className="brand-panel">
          <span className="eyebrow">{dict.app.eyebrow}</span>
          <h1>{dict.app.brandTitle}</h1>
          <p>{dict.app.brandDesc}</p>
        </aside>

        <main className="login-main">
          <form className="card" onSubmit={handleLogin} aria-labelledby="login-heading">
            <div className="section-head">
              <h2 id="login-heading">{dict.app.loginTitle}</h2>
              {langToggle}
            </div>
            <p style={{ color: "#475569", fontSize: "0.9rem", marginTop: "0.35rem" }}>
              {dict.app.loginSubtitle}
            </p>

            <div className="field">
              <label htmlFor="api-url">{dict.app.apiUrl}</label>
              <input
                id="api-url"
                type="text"
                required
                value={baseUrl}
                onChange={(e) => setBaseUrl(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="username">{dict.app.username}</label>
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
              <label htmlFor="password">{dict.app.password}</label>
              <input
                id="password"
                type="password"
                autoComplete="current-password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>

            <div className="role-presets" role="group" aria-label={dict.app.demoAccountsAria}>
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
              {submitting ? dict.app.connecting : dict.app.enterPanel}
            </button>
          </form>
        </main>
      </div>
    );
  }

  const pageTitle =
    activeTab === "dashboard"
      ? dict.dashboard.title
      : activeTab === "vulnerabilities"
        ? dict.vulns.title
        : activeTab === "assets"
          ? dict.assets.title
          : dict.providers.title;

  return (
    <div className="app-layout">
      <nav className="sidebar" aria-label={dict.app.navAria}>
        <div style={{ padding: "0.5rem 0.5rem 1rem" }}>
          <strong style={{ fontSize: "1.05rem" }}>VULNFOLLOWUP</strong>
          <div style={{ color: "#94a3b8", fontSize: "0.8rem" }}>
            {session.baseUrl || "Proxy HTTPS (/api)"}
          </div>
        </div>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "dashboard" ? "page" : undefined}
          onClick={() => setActiveTab("dashboard")}
        >
          📊 {dict.app.tabDashboard}
        </button>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "vulnerabilities" ? "page" : undefined}
          onClick={() => setActiveTab("vulnerabilities")}
        >
          🛡 {dict.app.tabVulnerabilities} ({vulns.length})
        </button>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "assets" ? "page" : undefined}
          onClick={() => setActiveTab("assets")}
        >
          🖥 {dict.app.tabAssets} ({assets.length})
        </button>

        <button
          type="button"
          className="nav-btn"
          aria-current={activeTab === "providers" ? "page" : undefined}
          onClick={() => setActiveTab("providers")}
        >
          🏢 {dict.app.tabProviders} ({providers.length})
        </button>

        <button
          type="button"
          className="nav-btn"
          style={{ marginTop: "auto" }}
          onClick={() => setSession(null)}
        >
          🔐 {dict.app.logout}
        </button>
      </nav>

      <main className="content">
        <header className="topbar">
          <div>
            <h1 style={{ fontSize: "1.5rem" }}>{pageTitle}</h1>
            <p style={{ color: "#475569", fontSize: "0.9rem" }}>
              {dict.app.activeSession} <strong>{session.username}</strong>{" "}
              {session.role === "VIEWER" && dict.app.readOnlyViewer}
            </p>
          </div>
          <div style={{ display: "flex", gap: "0.6rem", alignItems: "center", flexWrap: "wrap" }}>
            {langToggle}
            <span className="badge badge-role">
              {dict.app.roleLabel} {session.role}
            </span>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => void loadAll(session)}
            >
              {dict.app.reload}
            </button>
          </div>
        </header>

        {activeTab === "dashboard" && (
          <DashboardView
            session={session}
            lang={lang}
            summary={summary}
            vulnerabilities={vulns}
            providers={providers}
            loading={dashLoading}
            error={dashError}
            onFilterBySeverity={(sev) => handleFilterFromDashboard({ severity: sev })}
            onFilterByStatus={(st) => handleFilterFromDashboard({ status: st })}
          />
        )}

        {activeTab === "vulnerabilities" && (
          <VulnerabilitiesView
            session={session}
            lang={lang}
            vulnerabilities={vulns}
            assets={assets}
            loading={vulnLoading}
            error={vulnError}
            filters={vulnFilters}
            onFiltersChange={setVulnFilters}
            onRefreshAll={() => loadAll(session)}
          />
        )}

        {activeTab === "assets" && (
          <AssetsView
            session={session}
            lang={lang}
            assets={assets}
            providers={providers}
            loading={assetsLoading}
            error={assetsError}
            onRefreshAll={() => loadAll(session)}
          />
        )}

        {activeTab === "providers" && (
          <ProvidersView
            session={session}
            lang={lang}
            providers={providers}
            loading={provLoading}
            error={provError}
            onRefreshAll={() => loadAll(session)}
          />
        )}
      </main>
    </div>
  );
}
