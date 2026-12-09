import { ProviderReport, Severity, VulnerabilityItem } from "../types";

export function computeSeverityFromScore(score: number): Severity {
  if (Number.isNaN(score) || score <= 0) return "NINGUNA";
  if (score <= 3.9) return "BAJA";
  if (score <= 6.9) return "MEDIA";
  if (score <= 8.9) return "ALTA";
  return "CRITICA";
}

export function checkCvssCoherence(
  version: string,
  vectorString: string,
  baseScore: number,
  severity: Severity
): string | null {
  const trimmed = vectorString.trim();
  if (!trimmed) {
    return "El vector CVSS no puede estar vacío.";
  }
  if (version === "3.1" && !trimmed.startsWith("CVSS:3.1/")) {
    return "Incoherencia: declaraste versión 3.1 pero el vector no empieza por 'CVSS:3.1/'.";
  }
  if (version === "4.0" && !trimmed.startsWith("CVSS:4.0/")) {
    return "Incoherencia: declaraste versión 4.0 pero el vector no empieza por 'CVSS:4.0/'.";
  }
  if (Number.isNaN(baseScore) || baseScore < 0 || baseScore > 10) {
    return "La puntuación Base debe estar entre 0.0 y 10.0.";
  }
  const expected = computeSeverityFromScore(baseScore);
  if (expected !== severity) {
    return `Incoherencia: una puntuación de ${baseScore.toFixed(1)} corresponde a '${expected}', no a '${severity}'.`;
  }
  return null;
}

function triggerDownload(content: string, mimeType: string, filename: string) {
  const blob = new Blob([content], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

function csvCell(value: string | number | null | undefined): string {
  const text = value == null ? "" : String(value);
  return `"${text.replace(/"/g, '""')}"`;
}

function escapeHtml(value: string | number | null | undefined): string {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

export function exportVulnerabilitiesCsv(
  items: VulnerabilityItem[],
  filename = "vulnfollowup-report.csv"
) {
  const headers = [
    "CVE / Código",
    "Título",
    "Severidad CVSS",
    "Puntuación Base",
    "Estado",
    "Activos afectados",
    "Responsable",
    "Fecha reporte",
    "Fecha objetivo"
  ];
  const rows = items.map((v) =>
    [
      csvCell(v.cveId),
      csvCell(v.title),
      csvCell(v.severity ?? ""),
      csvCell(v.baseScore != null ? v.baseScore.toFixed(1) : ""),
      csvCell(v.status),
      csvCell(v.affectedAssets.join(" | ")),
      csvCell(v.assignedToUsername ?? "Sin asignar"),
      csvCell(v.reportedDate ?? ""),
      csvCell(v.targetResolutionDate ?? "")
    ].join(",")
  );
  const csv = "\uFEFF" + [headers.map(csvCell).join(","), ...rows].join("\r\n");
  triggerDownload(csv, "text/csv;charset=utf-8", filename);
}

export function exportVulnerabilitiesJson(
  items: VulnerabilityItem[],
  filename = "vulnfollowup-report.json"
) {
  const json = JSON.stringify(items, null, 2);
  triggerDownload(json, "application/json;charset=utf-8", filename);
}

export function exportVulnerabilitiesHtml(
  items: VulnerabilityItem[],
  title: string,
  filename = "vulnfollowup-report.html"
) {
  const generatedAt = new Date().toISOString().slice(0, 19).replace("T", " ");
  const rowsHtml = items
    .map(
      (v) => `
      <tr>
        <td><code>${escapeHtml(v.cveId)}</code></td>
        <td>${escapeHtml(v.title)}</td>
        <td><strong>${escapeHtml(v.severity ?? "—")}</strong> (${v.baseScore != null ? v.baseScore.toFixed(1) : "—"})</td>
        <td>${escapeHtml(v.status)}</td>
        <td>${escapeHtml(v.affectedAssets.join(", ") || "—")}</td>
        <td>${escapeHtml(v.assignedToUsername ?? "Sin asignar")}</td>
        <td>${escapeHtml(v.reportedDate ?? "—")} / ${escapeHtml(v.targetResolutionDate ?? "—")}</td>
      </tr>`
    )
    .join("");

  const html = `<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <title>${escapeHtml(title)}</title>
  <style>
    body { font-family: "Segoe UI", Arial, sans-serif; margin: 2rem; color: #0f172a; }
    h1 { margin-bottom: 0.25rem; }
    .meta { color: #475569; margin-bottom: 1.5rem; font-size: 0.9rem; }
    table { width: 100%; border-collapse: collapse; font-size: 0.88rem; }
    th, td { border: 1px solid #cbd5e1; padding: 0.55rem 0.7rem; text-align: left; }
    th { background: #f1f5f9; }
    @media print { body { margin: 0.5cm; } }
  </style>
</head>
<body>
  <h1>${escapeHtml(title)}</h1>
  <p class="meta">VulnFollowUp · DORA (EU 2022/2554) · Generado: ${escapeHtml(generatedAt)} · Registros: ${items.length}</p>
  <table>
    <thead>
      <tr>
        <th>CVE / Código</th>
        <th>Título</th>
        <th>Severidad CVSS</th>
        <th>Estado</th>
        <th>Activos afectados</th>
        <th>Responsable</th>
        <th>Reporte / Objetivo</th>
      </tr>
    </thead>
    <tbody>${rowsHtml}</tbody>
  </table>
</body>
</html>`;
  triggerDownload(html, "text/html;charset=utf-8", filename);
}

export function exportProviderReportHtml(
  report: ProviderReport,
  filename = `dora-provider-${report.providerId}.html`
) {
  const rowsHtml = report.pendingVulnerabilities
    .map(
      (v) => `
      <tr>
        <td><code>${escapeHtml(v.cveId)}</code></td>
        <td>${escapeHtml(v.title)}</td>
        <td>${escapeHtml(v.severity ?? "—")} (${v.baseScore != null ? v.baseScore.toFixed(1) : "—"})</td>
        <td>${escapeHtml(v.status)}</td>
        <td>${escapeHtml(v.targetResolutionDate ?? "—")}</td>
        <td>${escapeHtml(v.affectedAssetNames.join(", ") || "—")}</td>
      </tr>`
    )
    .join("");

  const html = `<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <title>Informe DORA - ${escapeHtml(report.providerName)}</title>
  <style>
    body { font-family: "Segoe UI", Arial, sans-serif; margin: 2rem; color: #0f172a; }
    .box { padding: 1rem; border: 1px solid #cbd5e1; border-radius: 8px; margin-bottom: 1.25rem; }
    table { width: 100%; border-collapse: collapse; font-size: 0.88rem; margin-top: 0.75rem; }
    th, td { border: 1px solid #cbd5e1; padding: 0.55rem 0.7rem; text-align: left; }
    th { background: #f1f5f9; }
  </style>
</head>
<body>
  <h1>Informe DORA de Proveedor TIC: ${escapeHtml(report.providerName)}</h1>
  <div class="box">
    <p><strong>Criticidad:</strong> ${escapeHtml(report.criticality)} · <strong>Revisión contrato:</strong> ${escapeHtml(report.contractReviewDate)} · <strong>Estado DORA:</strong> ${escapeHtml(report.doraStatus)}</p>
    <p><strong>Motivos de riesgo:</strong> ${escapeHtml(report.riskReasons.join("; ") || "Ninguno")}</p>
  </div>
  <h2>Vulnerabilidades pendientes (${report.pendingVulnerabilities.length})</h2>
  <table>
    <thead>
      <tr>
        <th>CVE</th><th>Título</th><th>CVSS</th><th>Estado</th><th>Fecha objetivo</th><th>Activos afectados</th>
      </tr>
    </thead>
    <tbody>${rowsHtml || '<tr><td colspan="6">Sin vulnerabilidades pendientes</td></tr>'}</tbody>
  </table>
</body>
</html>`;
  triggerDownload(html, "text/html;charset=utf-8", filename);
}
