# VulnFollowUp — Executive Summary & Bilingual Technical Glossary

- **Capstone Project (Proyecto Intermodular) · 2nd Year DAM (2026–2027)**
- **Institution:** Instituto Nebrija de Formación Profesional
- **Team:** Diego Verdaguer (`dverdaguersebastian`) & Dani Daroca (`danidaroca`)
- **Modules:** English Extension (*Ampliación de Inglés*) & Professional English (*Inglés Profesional*)

---

## 1. Executive Summary

**VulnFollowUp** is a centralized, strictly defensive vulnerability management and ICT third-party risk tracking platform designed to help small and medium-sized technology providers comply with **Regulation (EU) 2022/2554 — the Digital Operational Resilience Act (DORA)**. Under DORA, financial institutions must audit not only their internal infrastructure, but also the security posture, contractual review cycles, and remediation SLAs of their external ICT service providers. Existing enterprise GRC suites and active network scanners are prohibitively expensive and overly complex for SMEs, leaving many providers relying on fragmented spreadsheets without audit trails.

To bridge this gap, VulnFollowUp delivers a unified multiplatform ecosystem powered by a **Spring Boot 3 (Java 21)** REST backend and a normalized **MySQL (3NF)** relational database, consumed simultaneously by a **React/TypeScript Single-Page Application (SPA)** for desktop operations and a **Kotlin Android application** for field review and status updates over **HTTPS/TLS**:

1. **Standardized CVSS v3.1 & v4.0 Triage:** Ingests synthetic and public CVE datasets (`POST /api/vulnerabilities/import`) under atomic `@Transactional` rollback guarantees, validating vector prefixes, base score ranges (`0.0–10.0`), and qualitative severity alignment (`NINGUNA` to `CRITICA`).
2. **Auditable Remediation Workflow & RBAC:** Enforces server-side Role-Based Access Control (`ADMIN`, `ANALYST`, `VIEWER`) with BCrypt password hashing. Any lifecycle transition (`ABIERTA` → `PENDIENTE_REMEDIACION` → `RESUELTA` → `CERRADA`) requires mandatory technical evidence recorded in `remediation_comments` and `audit_logs`.
3. **Native DORA ICT Provider Governance (SGE):** Links every technical asset (`assets`) to its contracted ICT provider (`tic_providers`) and automatically flags a provider as **`EN_RIESGO`** (*At Risk*) whenever its `contract_review_date` expires or a `CRITICA` provider holds open critical CVEs (`GET /api/providers/{id}/report`).
4. **Accessible & Financially Viable Micro-SaaS:** Designed under **WCAG 2.1 Level AA** guidelines (contrast ratios ≥ 6.4:1, dual icon-and-label badges, ≥ 48dp mobile touch targets) and commercialized under a Spanish Limited Liability Company (**S.L.**) with tiered SaaS plans (€29 / €79 / €199 per month), reaching operational break-even at 12 active *Business* subscribers.

---

## 2. Bilingual Technical Glossary (English ↔ Spanish)

### 2.1. DORA Governance & ICT Third-Party Risk (SGE)

| # | English Term | Término en Español | Technical Definition in VulnFollowUp |
| :---: | :--- | :--- | :--- |
| 1 | **Digital Operational Resilience Act (DORA)** | Reglamento de Resiliencia Operativa Digital | EU Regulation 2022/2554 establishing uniform cybersecurity and ICT third-party risk requirements for financial entities and their suppliers. |
| 2 | **ICT Third-Party Service Provider** | Proveedor externo de servicios TIC | External vendor (`tic_providers`) supplying cloud, WAF, CDN, or backup infrastructure supporting an organization's IT assets. |
| 3 | **Contractual Review Date** | Fecha de revisión contractual | Mandatory deadline (`contract_review_date`) by which an ICT provider's SLA and security clauses must be audited or renewed. |
| 4 | **At-Risk Provider Status (`EN_RIESGO`)** | Estado de proveedor en riesgo | Automated DORA business rule triggered when a provider's contract review is overdue or a critical provider has open critical CVEs. |
| 5 | **IT Asset** | Activo tecnológico | Hardware, API, database, or web service (`assets`) registered by environment (`PRODUCCION`, `PREPRODUCCION`, `DESARROLLO`) and linked to a provider. |
| 6 | **Audit Trail / Audit Log** | Pista / Registro de auditoría | Chronological, tamper-evident record (`audit_logs`) tracking who performed a critical operation, when, and on which entity. |
| 7 | **Business Process Model and Notation (BPMN)** | Modelo y Notación de Procesos de Negocio | Standardized graphical workflow (`docs/sge/`) modeling provider onboarding, criticality evaluation, periodic review, and risk mitigation. |
| 8 | **Service-Level Agreement (SLA)** | Acuerdo de Nivel de Servicio | Contractual commitment defining expected uptime, security responsibilities, and target remediation timeframes. |

### 2.2. Vulnerability Management & CVSS Scoring

| # | English Term | Término en Español | Technical Definition in VulnFollowUp |
| :---: | :--- | :--- | :--- |
| 9 | **Common Vulnerabilities and Exposures (CVE)** | Vulnerabilidades y Exposiciones Comunes | Publicly standardized identifier (e.g., `CVE-2024-3094`) uniquely cataloging a known software or firmware security flaw. |
| 10 | **Common Vulnerability Scoring System (CVSS)** | Sistema Común de Puntuación de Vulnerabilidades | Open industry standard (`v3.1` and `v4.0`) used to compute a numeric Base score (`0.0–10.0`) and qualitative severity from technical metrics. |
| 11 | **CVSS Vector String** | Cadena de vector CVSS | Compact text representation of vulnerability metrics (e.g., `CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H`) validated by `CvssValidator`. |
| 12 | **Base Score** | Puntuación Base | Intrinsic severity score (`base_score`) reflecting exploitability and confidentiality/integrity/availability impact independent of time. |
| 13 | **Qualitative Severity Rating** | Severidad cualitativa | Discrete risk category (`NINGUNA`, `BAJA`, `MEDIA`, `ALTA`, `CRITICA`) derived strictly from the numeric CVSS Base score range. |
| 14 | **Remediation Lifecycle** | Ciclo de vida de remediación | Controlled state machine (`ABIERTA` → `PENDIENTE_REMEDIACION` → `RESUELTA` → `CERRADA`) governing vulnerability resolution. |
| 15 | **Remediation Evidence** | Evidencia de remediación | Mandatory technical note (`remediation_comments`) justifying a status change, such as a patch version or SHA-256 verification hash. |
| 16 | **Target Resolution Date** | Fecha objetivo de resolución | Planned deadline (`target_resolution_date`) for mitigating an open vulnerability according to its severity and asset criticality. |

### 2.3. Backend Architecture, Security & Persistence (AD / PSP)

| # | English Term | Término en Español | Technical Definition in VulnFollowUp |
| :---: | :--- | :--- | :--- |
| 17 | **Role-Based Access Control (RBAC)** | Control de acceso basado en roles | Server-side authorization model restricting endpoints according to user role (`ADMIN`, `ANALYST`, or read-only `VIEWER`). |
| 18 | **BCrypt Password Hashing** | Hash de contraseñas con BCrypt | Adaptive one-way cryptographic hashing (`BCryptPasswordEncoder`, strength 10) used to store credentials safely in `users.password_hash`. |
| 19 | **Transport Layer Security (HTTPS / TLS)** | Seguridad de la capa de transporte | Encrypted communication channel protecting credentials, tokens, and vulnerability reports in transit between clients and Spring Boot. |
| 20 | **Atomic Transaction & Rollback** | Transacción atómica y reversión | Database guarantee (`@Transactional`) ensuring batch JSON imports either persist completely or revert entirely on any validation error. |
| 21 | **Data Transfer Object (DTO)** | Objeto de transferencia de datos | Immutable Java `record` decoupling REST JSON payloads from internal JPA entities and lazy-loaded Hibernate proxies. |
| 22 | **Criteria API / JPA Specification** | API Criteria / Especificación JPA | Type-safe, parameterized dynamic query builder (`VulnerabilitySpecification`) combining optional filters without SQL injection risks. |
| 23 | **Many-to-Many Join Table** | Tabla intermedia Muchos a Muchos (N:M) | Relational bridge table (`vulnerability_assets`) associating multiple affected assets with multiple vulnerabilities. |
| 24 | **Thread Pool (`ExecutorService`)** | Pool de hilos de ejecución | Managed Java concurrency mechanism for executing asynchronous background tasks (heavy imports or report generation) safely. |
| 25 | **Mutual Exclusion / Synchronization** | Exclusión mutua / Sincronización | Concurrency control preventing race conditions and lost updates when multiple threads access a shared counter or registry. |

### 2.4. Multiplatform Clients & Web Accessibility (DI / PMDM)

| # | English Term | Término en Español | Technical Definition in VulnFollowUp |
| :---: | :--- | :--- | :--- |
| 26 | **Single-Page Application (SPA)** | Aplicación de página única | Web client (`desktop-client/`) that dynamically updates views via REST API calls without full browser page reloads. |
| 27 | **Web Content Accessibility Guidelines (WCAG 2.1 AA)** | Pautas de Accesibilidad para el Contenido Web | International W3C standard ensuring ≥ 4.5:1 text contrast, keyboard focus rings, dual non-color indicators, and accessible form errors. |
| 28 | **Touch Target Size** | Tamaño de área táctil | Minimum interactive control dimension (`≥ 48×48 dp` on Android, `≥ 44×44 px` on Web) preventing input errors on touchscreens. |
| 29 | **Dual Visual Coding** | Codificación visual dual | Pairing color cues with distinct symbols (`▲`, `◆`, `●`, `✓`, `⚠`) and text labels so color-blind users never rely on color alone. |
| 30 | **Read-Only View (`VIEWER`)** | Vista de solo lectura | UI mode that hides or disables mutation controls while preserving full filtering and inspection capabilities for auditors. |
| 31 | **Offline Local Cache** | Caché local sin conexión | On-device persistence layer (Room / DataStore on Android) allowing analysts to inspect previously synced vulnerabilities offline. |
| 32 | **Container Orchestration (`Docker Compose`)** | Orquestación de contenedores | Declarative setup bundling MySQL, the Spring Boot API, and the Nginx-served SPA for reproducible one-command deployment. |
