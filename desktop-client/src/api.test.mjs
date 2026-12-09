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

test("normalizeBaseUrl and VulnerabilitySummaryDto affectedAssets mapping match backend #10", () => {
  assert.equal(normalizeBaseUrl("https://localhost:8443///"), "https://localhost:8443");
  assert.equal(normalizeBaseUrl("/"), "");
  assert.deepEqual(
    mapAffectedAssets({
      id: 1,
      cveId: "CVE-2024-3094",
      affectedAssets: ["API de pagos", "Servidor de Aplicaciones Core"]
    }),
    ["API de pagos", "Servidor de Aplicaciones Core"]
  );
});
