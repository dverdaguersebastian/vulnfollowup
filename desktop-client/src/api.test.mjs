import test from "node:test";
import assert from "node:assert/strict";

function normalizeBaseUrl(raw) {
  const trimmed = raw.trim();
  if (trimmed === "/" || trimmed === "") return "";
  return trimmed.replace(/\/+$/, "");
}

function mapAffectedAssets(item) {
  const rawAssets = Array.isArray(item.affectedAssets)
    ? item.affectedAssets
    : Array.isArray(item.assets)
      ? item.assets
      : [];
  return rawAssets
    .map((a) => (typeof a === "string" ? a : String(a?.name ?? "")))
    .filter(Boolean);
}

function inferRole(username, explicitRole) {
  const upper = (explicitRole || "").toUpperCase();
  if (upper === "ADMIN" || upper === "ANALYST" || upper === "VIEWER") return upper;
  const u = username.toLowerCase();
  if (u.includes("admin") || u === "adm") return "ADMIN";
  if (u.includes("analyst") || u === "ana") return "ANALYST";
  return "VIEWER";
}

function computeSeverityFromScore(score) {
  if (Number.isNaN(score) || score <= 0) return "NINGUNA";
  if (score <= 3.9) return "BAJA";
  if (score <= 6.9) return "MEDIA";
  if (score <= 8.9) return "ALTA";
  return "CRITICA";
}

function checkCvssCoherence(version, vectorString, baseScore, severity) {
  const trimmed = vectorString.trim();
  if (!trimmed) return "empty";
  if (version === "3.1" && !trimmed.startsWith("CVSS:3.1/")) return "version_mismatch";
  if (version === "4.0" && !trimmed.startsWith("CVSS:4.0/")) return "version_mismatch";
  if (computeSeverityFromScore(baseScore) !== severity) return "severity_mismatch";
  return null;
}

test("normalizeBaseUrl, inferRole and affectedAssets mapping match backend #10", () => {
  assert.equal(normalizeBaseUrl("https://localhost:8443///"), "https://localhost:8443");
  assert.equal(normalizeBaseUrl("/"), "");
  assert.equal(inferRole("admin_demo"), "ADMIN");
  assert.equal(inferRole("analyst_demo"), "ANALYST");
  assert.equal(inferRole("viewer_demo"), "VIEWER");
  assert.equal(inferRole("custom", "ADMIN"), "ADMIN");
  assert.deepEqual(
    mapAffectedAssets({
      id: 1,
      cveId: "CVE-2024-3094",
      affectedAssets: ["API de pagos", "Servidor de Aplicaciones Core"]
    }),
    ["API de pagos", "Servidor de Aplicaciones Core"]
  );
});

test("CVSS Table 2 severity thresholds and coherence validation match PDF rules", () => {
  assert.equal(computeSeverityFromScore(0.0), "NINGUNA");
  assert.equal(computeSeverityFromScore(3.9), "BAJA");
  assert.equal(computeSeverityFromScore(4.0), "MEDIA");
  assert.equal(computeSeverityFromScore(8.9), "ALTA");
  assert.equal(computeSeverityFromScore(9.8), "CRITICA");
  assert.equal(
    checkCvssCoherence("3.1", "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", 9.8, "CRITICA"),
    null
  );
  assert.equal(
    checkCvssCoherence("4.0", "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", 9.8, "CRITICA"),
    "version_mismatch"
  );
  assert.equal(
    checkCvssCoherence("3.1", "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", 9.8, "BAJA"),
    "severity_mismatch"
  );
});
