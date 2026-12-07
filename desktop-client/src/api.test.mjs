import test from "node:test";
import assert from "node:assert/strict";

function normalizeBaseUrl(raw) {
  return raw.trim().replace(/\/+$/, "");
}

function inferRole(username, explicitRole) {
  const upper = (explicitRole || "").toUpperCase();
  if (upper === "ADMIN" || upper === "ANALYST" || upper === "VIEWER") return upper;
  const u = username.toLowerCase();
  if (u.includes("admin") || u === "adm") return "ADMIN";
  if (u.includes("analyst") || u === "ana") return "ANALYST";
  return "VIEWER";
}

test("normalizeBaseUrl strips trailing slashes and inferRole detects 3 RBAC roles", () => {
  assert.equal(normalizeBaseUrl("https://localhost:8443///"), "https://localhost:8443");
  assert.equal(inferRole("admin_demo"), "ADMIN");
  assert.equal(inferRole("analyst_demo"), "ANALYST");
  assert.equal(inferRole("viewer_demo"), "VIEWER");
  assert.equal(inferRole("custom", "ADMIN"), "ADMIN");
});
