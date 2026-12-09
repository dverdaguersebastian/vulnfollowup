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
  assignedToUsername?: string | null;
  affectedAssets: string[];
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
    const msg = await readApiError(loginRes, `Error al iniciar sesión (HTTP ${loginRes.status}).`);
    throw new Error(msg);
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

export async function fetchVulnerabilities(session: AuthSession): Promise<VulnerabilityItem[]> {
  const res = await fetch(`${session.baseUrl}/api/vulnerabilities`, {
    headers: { Authorization: session.authHeader, Accept: "application/json" }
  });
  if (!res.ok) {
    throw new Error(await readApiError(res, `Error al consultar vulnerabilidades (HTTP ${res.status}).`));
  }
  return mapVulnerabilityPage(await res.json());
}

export async function fetchProviders(session: AuthSession): Promise<TicProviderItem[]> {
  const res = await fetch(`${session.baseUrl}/api/providers`, {
    headers: { Authorization: session.authHeader, Accept: "application/json" }
  });
  if (!res.ok) {
    throw new Error(await readApiError(res, `Error al consultar proveedores TIC (HTTP ${res.status}).`));
  }
  return (await res.json()) as TicProviderItem[];
}
