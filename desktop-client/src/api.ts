import {
  AssetItem,
  AssetPayload,
  AsyncJobItem,
  AuthSession,
  CreateVulnerabilityPayload,
  CvssPayload,
  DashboardSummary,
  ImportReport,
  ProviderPayload,
  ProviderReport,
  TicProviderItem,
  UserRole,
  VulnerabilityDetail,
  VulnerabilityFilters,
  VulnerabilityItem,
  VulnerabilityStatus
} from "./types";

export type {
  AssetItem,
  AssetPayload,
  AsyncJobItem,
  AuthSession,
  CreateVulnerabilityPayload,
  CvssPayload,
  DashboardSummary,
  ImportReport,
  ProviderAsset,
  ProviderPayload,
  ProviderReport,
  TicProviderItem,
  UserRole,
  VulnerabilityDetail,
  VulnerabilityFilters,
  VulnerabilityItem
} from "./types";

export function normalizeBaseUrl(raw: string): string {
  const trimmed = raw.trim();
  if (trimmed === "/" || trimmed === "") return "";
  return trimmed.replace(/\/+$/, "");
}

export function inferRole(username: string, explicitRole?: string): UserRole {
  const upper = (explicitRole || "").toUpperCase();
  if (upper === "ADMIN" || upper === "ANALYST" || upper === "VIEWER") {
    return upper;
  }
  const u = username.toLowerCase();
  if (u.includes("admin") || u === "adm") return "ADMIN";
  if (u.includes("analyst") || u === "ana") return "ANALYST";
  return "VIEWER";
}

export function mapVulnerabilityPage(raw: unknown): VulnerabilityItem[] {
  const list: Record<string, unknown>[] = Array.isArray(raw)
    ? (raw as Record<string, unknown>[])
    : Array.isArray((raw as { content?: unknown[] })?.content)
      ? ((raw as { content: Record<string, unknown>[] }).content)
      : [];

  return list.map((item, idx) => {
    const rawAssets = Array.isArray(item.affectedAssets)
      ? item.affectedAssets
      : Array.isArray(item.assets)
        ? item.assets
        : [];
    return {
      id: Number(item.id ?? idx + 1),
      cveId: String(item.cveId ?? item.cve_id ?? "SIN-ID"),
      title: String(item.title ?? ""),
      status: String(item.status ?? "ABIERTA"),
      severity: item.severity ? String(item.severity) : null,
      baseScore: item.baseScore != null ? Number(item.baseScore) : null,
      reportedDate: item.reportedDate ? String(item.reportedDate) : null,
      targetResolutionDate: item.targetResolutionDate ? String(item.targetResolutionDate) : null,
      assignedToUsername: item.assignedToUsername ? String(item.assignedToUsername) : null,
      affectedAssets: rawAssets
        .map((a: unknown) => (typeof a === "string" ? a : String((a as { name?: unknown })?.name ?? "")))
        .filter(Boolean)
    };
  });
}

async function readApiError(res: Response, fallback: string): Promise<string> {
  try {
    const err = (await res.json()) as { message?: string; error?: string };
    return err.message || err.error || fallback;
  } catch {
    return fallback;
  }
}

async function parseApiError(res: Response, fallback: string): Promise<string> {
  try {
    const body = (await res.json()) as {
      message?: string;
      error?: string;
      details?: string[];
    };
    const main = body.message || body.error || fallback;
    if (Array.isArray(body.details) && body.details.length > 0) {
      return `${main}: ${body.details.join(" | ")}`;
    }
    return `${main} (HTTP ${res.status})`;
  } catch {
    return `${fallback} (HTTP ${res.status})`;
  }
}

function authHeaders(session: AuthSession, json = false): HeadersInit {
  const headers: Record<string, string> = {
    Authorization: session.authHeader,
    Accept: "application/json"
  };
  if (json) {
    headers["Content-Type"] = "application/json";
  }
  return headers;
}

export async function loginAgainstApi(
  rawBaseUrl: string,
  username: string,
  password: string,
  selectedHintRole?: UserRole
): Promise<AuthSession> {
  const baseUrl = normalizeBaseUrl(rawBaseUrl);
  if (!username.trim() || !password) {
    throw new Error("Debes completar el usuario y la contraseña.");
  }

  let loginRes: Response;
  try {
    loginRes = await fetch(`${baseUrl}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ username: username.trim(), password })
    });
  } catch {
    throw new Error(
      `No se pudo conectar con ${baseUrl || "/api"}. Verifica que el backend HTTPS esté activo (o usa '/' con el proxy Vite en desarrollo).`
    );
  }

  if (!loginRes.ok) {
    if (loginRes.status === 401 || loginRes.status === 403) {
      throw new Error("Credenciales rechazadas por el servidor (HTTP 401/403).");
    }
    throw new Error(await parseApiError(loginRes, "Error al iniciar sesión"));
  }

  const data = (await loginRes.json()) as {
    token?: string;
    tokenType?: string;
    username?: string;
    role?: string;
  };
  if (!data.token) {
    throw new Error("El servidor no devolvió un token JWT válido.");
  }

  return {
    baseUrl,
    username: data.username || username.trim(),
    role: inferRole(username, data.role || selectedHintRole),
    authHeader: `${data.tokenType || "Bearer"} ${data.token}`
  };
}

export async function fetchDashboardSummary(session: AuthSession): Promise<DashboardSummary> {
  const res = await fetch(`${session.baseUrl}/api/dashboard/summary`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al consultar el dashboard"));
  }
  return (await res.json()) as DashboardSummary;
}

export function mapVulnerabilityPage(raw: unknown): VulnerabilityItem[] {
  const list: Record<string, unknown>[] = Array.isArray(raw)
    ? (raw as Record<string, unknown>[])
    : Array.isArray((raw as { content?: unknown[] })?.content)
      ? ((raw as { content: Record<string, unknown>[] }).content)
      : [];

  return list.map((item, idx) => ({
    id: Number(item.id ?? idx + 1),
    cveId: String(item.cveId ?? item.cve_id ?? "SIN-ID"),
    title: String(item.title ?? ""),
    status: String(item.status ?? "ABIERTA"),
    severity: item.severity ? String(item.severity) : null,
    baseScore: item.baseScore != null ? Number(item.baseScore) : null,
    reportedDate: item.reportedDate ? String(item.reportedDate) : null,
    targetResolutionDate: item.targetResolutionDate ? String(item.targetResolutionDate) : null,
    assignedToUsername: item.assignedToUsername ? String(item.assignedToUsername) : null,
    affectedAssets: Array.isArray(item.affectedAssets ?? item.assets)
      ? ((item.affectedAssets ?? item.assets) as unknown[])
          .map((a: unknown) =>
            typeof a === "string" ? a : String((a as { name?: unknown })?.name ?? "")
          )
          .filter(Boolean)
      : [],
    assetCount: item.assetCount != null ? Number(item.assetCount) : undefined
  }));
}

export async function fetchVulnerabilities(
  session: AuthSession,
  filters: VulnerabilityFilters = {}
): Promise<VulnerabilityItem[]> {
  const params = new URLSearchParams({ size: "100" });
  if (filters.severity) params.set("severity", filters.severity);
  if (filters.status) params.set("status", filters.status);
  if (filters.assetId !== undefined && filters.assetId !== "") {
    params.set("assetId", String(filters.assetId));
  }
  if (filters.minScore && filters.minScore.trim() !== "") {
    params.set("minScore", filters.minScore.trim());
  }
  if (filters.maxScore && filters.maxScore.trim() !== "") {
    params.set("maxScore", filters.maxScore.trim());
  }

  const res = await fetch(`${session.baseUrl}/api/vulnerabilities?${params.toString()}`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al consultar vulnerabilidades"));
  }
  return mapVulnerabilityPage(await res.json());
}

export async function fetchVulnerabilityDetail(
  session: AuthSession,
  id: number
): Promise<VulnerabilityDetail> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities/${id}`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al cargar el detalle de la vulnerabilidad"));
  }
  return (await res.json()) as VulnerabilityDetail;
}

export async function createVulnerability(
  session: AuthSession,
  payload: CreateVulnerabilityPayload
): Promise<VulnerabilityDetail> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities`, {
    method: "POST",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo registrar la vulnerabilidad"));
  }
  return (await res.json()) as VulnerabilityDetail;
}

export async function updateVulnerabilityStatus(
  session: AuthSession,
  id: number,
  newStatus: VulnerabilityStatus,
  comment: string
): Promise<VulnerabilityDetail> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities/${id}/status`, {
    method: "PATCH",
    headers: authHeaders(session, true),
    body: JSON.stringify({ newStatus, comment })
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo actualizar el estado"));
  }
  return (await res.json()) as VulnerabilityDetail;
}

export async function addCvssAssessment(
  session: AuthSession,
  id: number,
  payload: CvssPayload
): Promise<VulnerabilityDetail> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities/${id}/assessment`, {
    method: "POST",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo registrar la valoración CVSS"));
  }
  return (await res.json()) as VulnerabilityDetail;
}

export async function importVulnerabilitiesJson(
  session: AuthSession,
  rawJsonText: string
): Promise<ImportReport> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities/import`, {
    method: "POST",
    headers: authHeaders(session, true),
    body: rawJsonText
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al importar el fichero JSON"));
  }
  return (await res.json()) as ImportReport;
}

export async function fetchAssets(session: AuthSession): Promise<AssetItem[]> {
  const res = await fetch(`${session.baseUrl}/api/assets`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al consultar activos"));
  }
  return (await res.json()) as AssetItem[];
}

export async function createAsset(
  session: AuthSession,
  payload: AssetPayload
): Promise<AssetItem> {
  const res = await fetch(`${session.baseUrl}/api/assets`, {
    method: "POST",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo crear el activo"));
  }
  return (await res.json()) as AssetItem;
}

export async function updateAsset(
  session: AuthSession,
  id: number,
  payload: AssetPayload
): Promise<AssetItem> {
  const res = await fetch(`${session.baseUrl}/api/assets/${id}`, {
    method: "PUT",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo actualizar el activo"));
  }
  return (await res.json()) as AssetItem;
}

export async function fetchProviders(session: AuthSession): Promise<TicProviderItem[]> {
  const res = await fetch(`${session.baseUrl}/api/providers`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al consultar proveedores TIC"));
  }
  return (await res.json()) as TicProviderItem[];
}

export async function createProvider(
  session: AuthSession,
  payload: ProviderPayload
): Promise<TicProviderItem> {
  const res = await fetch(`${session.baseUrl}/api/providers`, {
    method: "POST",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo crear el proveedor TIC"));
  }
  return (await res.json()) as TicProviderItem;
}

export async function updateProvider(
  session: AuthSession,
  id: number,
  payload: ProviderPayload
): Promise<TicProviderItem> {
  const res = await fetch(`${session.baseUrl}/api/providers/${id}`, {
    method: "PUT",
    headers: authHeaders(session, true),
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo actualizar el proveedor TIC"));
  }
  return (await res.json()) as TicProviderItem;
}

export async function fetchProviderReport(
  session: AuthSession,
  providerId: number
): Promise<ProviderReport> {
  const res = await fetch(`${session.baseUrl}/api/providers/${providerId}/report`, {
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "Error al consultar el informe del proveedor"));
  }
  return (await res.json()) as ProviderReport;
}

export async function triggerAsyncReport(session: AuthSession): Promise<AsyncJobItem> {
  const res = await fetch(`${session.baseUrl}/api/jobs/report`, {
    method: "POST",
    headers: authHeaders(session)
  });
  if (!res.ok) {
    throw new Error(await parseApiError(res, "No se pudo lanzar el informe asíncrono"));
  }
  return (await res.json()) as AsyncJobItem;
}
