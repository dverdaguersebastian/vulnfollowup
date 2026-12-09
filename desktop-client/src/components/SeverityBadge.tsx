import { Language, Severity } from "../types";
import { t } from "../i18n";

interface SeverityBadgeProps {
  severity?: string | null;
  score?: number | null;
  lang: Language;
  showReading?: boolean;
}

function normalizeSeverity(sev?: string | null): Severity {
  const upper = (sev || "MEDIA").toUpperCase();
  if (
    upper === "CRITICA" ||
    upper === "ALTA" ||
    upper === "MEDIA" ||
    upper === "BAJA" ||
    upper === "NINGUNA"
  ) {
    return upper;
  }
  return "MEDIA";
}

export function SeverityBadge({ severity, score, lang, showReading = false }: SeverityBadgeProps) {
  const dict = t(lang);
  const norm = normalizeSeverity(severity);
  const label = dict.severityLabels[norm];
  const reading = dict.severityReadings[norm];
  const suffix = score != null ? ` ${score.toFixed(1)}` : "";

  let symbol = "●";
  let cls = "badge badge-medium";
  if (norm === "CRITICA") {
    symbol = "▲";
    cls = "badge badge-critical";
  } else if (norm === "ALTA") {
    symbol = "◆";
    cls = "badge badge-high";
  } else if (norm === "BAJA" || norm === "NINGUNA") {
    symbol = "✓";
    cls = "badge badge-ok";
  }

  return (
    <div className="severity-cell">
      <span className={cls} title={reading}>
        <span aria-hidden="true">{symbol}</span> {label}
        {suffix}
      </span>
      {showReading && <span className="severity-reading">{reading}</span>}
    </div>
  );
}

export function StatusPill({ status, lang }: { status: string; lang: Language }) {
  const dict = t(lang);
  const upper = status.toUpperCase();
  const label =
    dict.statusLabels[upper as keyof typeof dict.statusLabels] ?? status;

  let cls = "status-pill";
  if (upper === "ABIERTA") cls += " status-open";
  else if (upper === "PENDIENTE_REMEDIACION") cls += " status-pending";
  else if (upper === "RESUELTA") cls += " status-resolved";
  else cls += " status-closed";

  return <span className={cls}>{label}</span>;
}
