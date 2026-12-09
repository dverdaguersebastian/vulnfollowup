export type Language = "es" | "en";

export type UserRole = "ADMIN" | "ANALYST" | "VIEWER";

export type Severity = "NINGUNA" | "BAJA" | "MEDIA" | "ALTA" | "CRITICA";

export type VulnerabilityStatus =
  | "ABIERTA"
  | "PENDIENTE_REMEDIACION"
  | "RESUELTA"
  | "CERRADA";

export type Environment = "PRODUCCION" | "PREPRODUCCION" | "DESARROLLO";

export type AssetStatus = "ACTIVO" | "INACTIVO" | "MANTENIMIENTO";

export type Criticality = "BAJA" | "MEDIA" | "ALTA" | "CRITICA";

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
  status: VulnerabilityStatus | string;
  severity?: Severity | string | null;
  baseScore?: number | null;
  reportedDate?: string | null;
  targetResolutionDate?: string | null;
  assignedToUsername?: string | null;
  affectedAssets: string[];
  assetCount?: number;
}

export interface AssetItem {
  id: number;
  name: string;
  type: string;
  environment: Environment | string;
  manager: string;
  status: AssetStatus | string;
  providerId?: number | null;
  providerName?: string | null;
  description?: string | null;
  createdAt?: string | null;
}

export interface AssetPayload {
  name: string;
  type: string;
  environment: Environment;
  manager: string;
  status: AssetStatus;
  providerId: number | null;
  description: string | null;
}

export interface CvssAssessmentItem {
  id: number;
  version: string;
  vectorString: string;
  baseScore: number;
  severity: Severity | string;
  isCurrent: boolean;
  assessmentDate: string;
  notes?: string | null;
}

export interface RemediationCommentItem {
  id: number;
  commentText: string;
  previousStatus?: VulnerabilityStatus | string | null;
  newStatus?: VulnerabilityStatus | string | null;
  authorUsername?: string | null;
  createdAt: string;
}

export interface VulnerabilityDetail {
  id: number;
  cveId: string;
  title: string;
  description: string;
  status: VulnerabilityStatus | string;
  reportedDate: string;
  targetResolutionDate?: string | null;
  assignedToUsername?: string | null;
  assets: AssetItem[];
  cvssAssessments: CvssAssessmentItem[];
  remediationComments: RemediationCommentItem[];
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface CvssPayload {
  version: "3.1" | "4.0";
  vectorString: string;
  baseScore: number;
  severity: Severity;
  notes?: string | null;
}

export interface CreateVulnerabilityPayload {
  cveId: string;
  title: string;
  description: string;
  status?: VulnerabilityStatus;
  reportedDate: string;
  targetResolutionDate?: string | null;
  assignedToUserId?: number | null;
  assetIds: number[];
  cvss: CvssPayload;
}

export interface VulnerabilityFilters {
  severity?: Severity | "";
  status?: VulnerabilityStatus | "";
  assetId?: number | "";
  minScore?: string;
  maxScore?: string;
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
  criticality: Criticality | string;
  contractRef?: string | null;
  contractStartDate?: string | null;
  contractReviewDate: string;
  contactName?: string | null;
  contactEmail?: string | null;
  contactPhone?: string | null;
  isActive: boolean;
  doraStatus: "CONFORME" | "EN_RIESGO" | string;
  riskReasons: string[];
  assets: ProviderAsset[];
}

export interface ProviderPayload {
  name: string;
  serviceProvided: string;
  criticality: Criticality;
  contractRef?: string | null;
  contractStartDate?: string | null;
  contractReviewDate: string;
  contactName?: string | null;
  contactEmail?: string | null;
  contactPhone?: string | null;
  isActive: boolean;
}

export interface ProviderPendingVulnerability {
  id: number;
  cveId: string;
  title: string;
  status: VulnerabilityStatus | string;
  severity?: Severity | string | null;
  baseScore?: number | null;
  targetResolutionDate?: string | null;
  affectedAssetNames: string[];
}

export interface ProviderReport {
  providerId: number;
  providerName: string;
  criticality: Criticality | string;
  contractReviewDate: string;
  doraStatus: "CONFORME" | "EN_RIESGO" | string;
  riskReasons: string[];
  assets: ProviderAsset[];
  pendingVulnerabilities: ProviderPendingVulnerability[];
}

export interface DashboardSummary {
  totalVulnerabilities: number;
  totalAssets: number;
  activeProviders: number;
  averageBaseScore: number;
  byStatus: Record<string, number>;
  bySeverity: Record<string, number>;
}

export interface ImportReport {
  totalProcessed: number;
  importedCount: number;
  skippedDuplicates: number;
  warnings: string[];
}

export interface AsyncJobItem {
  jobId: string;
  type: string;
  status: string;
  requestedBy?: string | null;
  message?: string | null;
  resultSummary?: string | null;
}
