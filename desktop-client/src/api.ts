export type UserRole = "ADMIN" | "ANALYST" | "VIEWER";

export interface AuthSession {
  baseUrl: string;
  username: string;
  role: UserRole;
  authHeader: string;
}

export interface VulnerabilityItem {
  id: number;
  cveId: string;
  title: string;
  status: string;
  severity?: string | null;
  baseScore?: number | null;
  reportedDate?: string | null;
  targetResolutionDate?: string | null;
  affectedAssets?: string[];
}

export interface ProviderAsset {
  id: number;
  name: string;
  type: string;
  environment: string;
  manager: string;
  status: string;
}

export interface TicProviderItem {
  id: number;
  name: string;
  serviceProvided: string;
  criticality: string;
  contractRef?: string | null;
  contractReviewDate: string;
  doraStatus: "CONFORME" | "EN_RIESGO" | string;
  riskReasons: string[];
  assets: ProviderAsset[];
}

export function normalizeBaseUrl(raw: string): string {
  return raw.trim().replace(/\/+$/, "");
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

export function encodeBasicAuth(username: string, password: string): string {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  let binary = "";
  for (const b of bytes) binary += String.fromCharCode(b);
  return `Basic ${btoa(binary)}`;
}

export async function loginAgainstApi(
  rawBaseUrl: string,
  username: string,
  password: string,
  selectedHintRole?: UserRole
): Promise<AuthSession> {
  const baseUrl = normalizeBaseUrl(rawBaseUrl);
  if (!baseUrl || !username.trim() || !password) {
    throw new Error("Debes completar la URL HTTPS, el usuario y la contraseña.");
  }

  let loginRes: Response;
  try {
    loginRes = await fetch(`${baseUrl}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ username: username.trim(), password })
    });
  } catch {
    throw new Error(`No se pudo conectar con ${baseUrl}. Verifica que el backend HTTPS esté activo y el certificado SSL aceptado.`);
  }

  if (loginRes.ok) {
    const data = await loginRes.json();
    const token: string | undefined = data.token || data.accessToken || data.jwt;
    return {
      baseUrl,
      username: data.username || username.trim(),
      role: inferRole(username, data.role || selectedHintRole),
      authHeader: token ? `Bearer ${token}` : encodeBasicAuth(username.trim(), password)
    };
  }

  if (loginRes.status === 401 || loginRes.status === 403) {
    throw new Error("Credenciales rechazadas por el servidor (HTTP 401/403).");
  }

  // shortcut: HTTP Basic fallback against /api/providers while #10 (/api/auth/login) is pending
  if (loginRes.status === 404 || loginRes.status === 405) {
    const basic = encodeBasicAuth(username.trim(), password);
    const probe = await fetch(`${baseUrl}/api/providers`, {
      headers: { Authorization: basic, Accept: "application/json" }
    });
    if (probe.ok) {
      return {
        baseUrl,
        username: username.trim(),
        role: selectedHintRole || inferRole(username),
        authHeader: basic
      };
    }
    if (probe.status === 401 || probe.status === 403) {
      throw new Error("Usuario o contraseña inválidos (HTTP 401).");
    }
  }

  throw new Error(`Error inesperado al iniciar sesión (HTTP ${loginRes.status}).`);
}

export async function fetchVulnerabilities(session: AuthSession): Promise<VulnerabilityItem[]> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities`, {
    headers: { Authorization: session.authHeader, Accept: "application/json" }
  });
  if (!res.ok) {
    throw new Error(
      res.status === 404
        ? "Endpoint GET /api/vulnerabilities aún pendiente de publicar en el backend (tarea #10)."
        : `Error al consultar vulnerabilidades (HTTP ${res.status}).`
    );
  }
  const raw = await res.json();
  const list: Record<string, unknown>[] = Array.isArray(raw)
    ? raw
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
    affectedAssets: Array.isArray(item.assets)
      ? item.assets.map((a: unknown) => (typeof a === "string" ? a : String((a as { name?: unknown })?.name ?? "")))
      : []
  }));
}

export async function fetchProviders(session: AuthSession): Promise<TicProviderItem[]> {
  const res = await fetch(`${session.baseUrl}/api/providers`, {
    headers: { Authorization: session.authHeader, Accept: "application/json" }
  });
  if (!res.ok) {
    throw new Error(`Error al consultar proveedores TIC (HTTP ${res.status}).`);
  }
  return (await res.json()) as TicProviderItem[];
}
