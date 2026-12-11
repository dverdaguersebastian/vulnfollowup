# VulnFollowUp — Vulnerability Management & ICT Provider Governance Platform (DORA)

> **Final Capstone Project (*Proyecto Intermodular*) · Milestone Release (60–70%)**  
> **Program:** 2nd Year, Higher Technician in Multiplatform Application Development (DAM)  
> **Academic Year:** 2026–2027 · **Institution:** Instituto Nebrija de Formación Profesional  
> **Authors:** Diego Verdaguer (`dverdaguersebastian`) & Dani Daroca (`danidaroca`)

---

## 📖 Overview

**VulnFollowUp** is a centralized, strictly **defensive** vulnerability tracking and ICT third-party risk management platform engineered in compliance with **EU Regulation 2022/2554 (DORA — Digital Operational Resilience Act)**.

It allows organizations and their ICT suppliers to inventory critical assets linked to external providers (`tic_providers`), ingest synthetic or public CVE datasets under atomic database transactions, validate **CVSS v3.1 & v4.0 Base** vectors and scores, enforce auditable remediation lifecycles (`remediation_comments` + `audit_logs`), execute heavy imports/reports asynchronously via `ExecutorService`, and monitor DORA compliance (`EN_RIESGO` vs `CONFORME`) across Web and Android clients over **HTTPS/TLS**.

---

## 🗂️ Repository Structure

```text
vulnfollowup/
├── backend/                  # Spring Boot 3.3.4 REST API (HTTPS/TLS, JWT RBAC, JPA + JDBC, Concurrency)
│   ├── mvnw / mvnw.cmd       # Maven Wrapper (no global Maven installation required)
│   ├── src/                  # Layered architecture: web/, service/, repository/, model/, security/, concurrency/
│   └── tests/                # Reproducible Postman Collection (28 tests) & Local HTTPS Environment
├── desktop-client/           # React 19 + TypeScript + Vite SPA Client (WCAG 2.1 AA)
├── android-app/              # Kotlin + Jetpack Compose Material 3 Mobile App (Gradle Wrapper included)
├── database/                 # 3NF Relational Model (schema.sql, data.sql, DIAGRAMA_ER.md, Diagrama_ER.png)
├── data/                     # Synthetic & Public Seed Datasets (20 CVEs, 5 Assets, 3 ICT Providers, 3 Users)
├── docs/                     # Project Milestone Report & Transversal Modules
│   ├── VulnFollowUp - Memoria Tecnica Hito Seguimiento (60-70%).pdf
│   ├── ui/                   # Static Figma Wireframe Backups (PNG) & Screen <-> REST Endpoint Mapping
│   ├── sge/                  # BPMN 2.0 Process Model (.bpmn, .svg) & DORA ICT Provider Governance Docs
│   ├── ipe/                  # Business Plan & SWOT/CAME PDF, Excel Budget (.xlsx), Legal Form & Minutes
│   ├── english/              # Executive Summary & 32-Term Bilingual Technical Glossary
│   ├── digitalizacion/       # Digital Maturity Diagnosis, THD Map & End-to-End Data Flow Draft
│   └── sostenibilidad/       # ODS Alignment (8, 9, 12, 16) & Green Software Practices Draft
├── .env.example              # Externalized configuration template (zero real secrets committed)
├── .gitignore                # Multiplatform exclusions (binaries, IDE files, .env, *.p12, *.jks, *.key)
├── BITACORA.md               # Step-by-step Technical Decision Log (Spanish)
├── EXPLICACION_ARCHIVOS.md   # File-by-file Backend Architecture Study Guide (Spanish)
└── README.md                 # Main Technical Setup & Verification Guide (English)
```

---

## ⚙️ Prerequisites

- **Java JDK 21+** (`JAVA_HOME` configured; Maven is bundled via `backend/mvnw` / `mvnw.cmd`).
- **MySQL Server 8.0+** (for local runtime; automated tests run isolated on in-memory **H2** without MySQL).
- **Node.js 20+ & npm** (for `desktop-client/`).
- **Android SDK (API 36/37) & JDK 17/21+** (for `android-app/`, bundled with `./gradlew` / `gradlew.bat`).
- **Postman** (to execute the automated API test collection; disable *"SSL certificate verification"* in Postman Settings for local self-signed TLS).

---

## 🚀 Quick Start & Local Environment Setup

### 1. Database Initialization (MySQL 8)

Create the database, local user, 8 normalized tables (`schema.sql`), and initial demo records (`data.sql`):

```sql
CREATE DATABASE IF NOT EXISTS vulnfollowup_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'vulnfollowup_dev'@'localhost' IDENTIFIED BY 'ChangeMeLocal123!';
GRANT ALL PRIVILEGES ON vulnfollowup_db.* TO 'vulnfollowup_dev'@'localhost';
FLUSH PRIVILEGES;
```

```bash
mysql -u vulnfollowup_dev -p vulnfollowup_db < database/schema.sql
mysql -u vulnfollowup_dev -p vulnfollowup_db < database/data.sql
```

### 2. Generate Local HTTPS / SSL Certificate (`PKCS12`)

Following security guidelines, **no private keys or keystores are stored in Git** (`.gitignore` excludes `*.p12`, `*.jks`, `*.key`, `.env`). Generate a local self-signed `PKCS12` certificate inside `backend/certs/` using `keytool` (included with any JDK):

```bash
mkdir -p backend/certs
keytool -genkeypair \
  -alias vulnfollowup-local \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore backend/certs/vulnfollowup-keystore.p12 \
  -validity 365 \
  -storepass changeit \
  -dname "CN=localhost, OU=2DAM, O=Instituto Nebrija, L=Madrid, C=ES" \
  -ext "SAN=dns:localhost,ip:127.0.0.1,ip:10.0.2.2"
```

*(Alternatively with OpenSSL: generate `cert.pem` + `key.pem` and export with `openssl pkcs12 -export -out backend/certs/vulnfollowup-keystore.p12 -name vulnfollowup-local`).*

### 3. Configure Environment Variables & Start the HTTPS Backend

Copy `.env.example` values into your shell environment (or IDE run configuration) and start Spring Boot on **`https://localhost:8443`**:

```bash
cd backend
# Windows PowerShell example:
$env:DB_PASSWORD="ChangeMeLocal123!"
$env:JWT_SECRET="replace-with-random-256-bit-secret-minimum-32-chars!"
.\mvnw.cmd spring-boot:run

# Linux / macOS example:
DB_PASSWORD="ChangeMeLocal123!" JWT_SECRET="replace-with-random-256-bit-secret-minimum-32-chars!" ./mvnw spring-boot:run
```

Once running, seed the 20 validated CVEs (CVSS v3.1 & v4.0) via Postman or `curl -k` using `data/vulnerabilities.json` against `POST https://localhost:8443/api/vulnerabilities/import`.

### 4. Run Automated Backend Test Suite (Zero Manual Setup)

All **41 unit, persistence, rollback, RBAC, and concurrency race-condition tests** run against in-memory H2 with zero external dependencies:

```bash
cd backend
.\mvnw.cmd test      # Windows
./mvnw test          # Linux / macOS
```

---

## 🧪 Postman Verification & Demo RBAC Accounts

1. Open **Postman** → **Import** both files from [`backend/tests/`](./backend/tests/):
   - Collection: [`VulnFollowUp.postman_collection.json`](./backend/tests/VulnFollowUp.postman_collection.json) (**6 folders · 28 automated requests**)
   - Environment: [`VulnFollowUp.local.postman_environment.json`](./backend/tests/VulnFollowUp.local.postman_environment.json) (`baseUrl = https://localhost:8443`)
2. Select the **`VulnFollowUp Local HTTPS`** environment and disable *SSL certificate verification* in Postman Settings (for the local self-signed certificate).
3. Run the collection in order (**01 → 06**). The login requests automatically capture and store JWT tokens for all three RBAC profiles:

| Demo Username | Demo Password | RBAC Role | Verified Server Permissions |
| :--- | :--- | :---: | :--- |
| `admin_demo` | `Admin1234!` | **`ADMIN`** | Full access, including **`POST` / `PUT /api/providers`** (ICT provider onboarding & contract updates). |
| `analyst_demo` | `Analyst1234!` | **`ANALYST`** | Asset CRUD, CVE creation, CVSS v3.1/v4.0 assessments, status changes with mandatory evidence, async jobs (`403` on provider writes). |
| `viewer_demo` | `Viewer1234!` | **`VIEWER`** | **Strict read-only** access (`GET` on dashboard, vulnerabilities, assets, providers & reports; `403 Forbidden` on any mutation). |

---

## 💻 Running the Multiplatform Clients

### Desktop / Web SPA (`desktop-client/`)
```bash
cd desktop-client
npm install
npm test
npm run dev          # Opens http://localhost:5173 (includes /api Vite HTTPS proxy to https://localhost:8443)
```

### Android Mobile App (`android-app/`)
```bash
cd android-app
.\gradlew.bat testDebugUnitTest assembleDebug   # Windows
./gradlew testDebugUnitTest assembleDebug       # Linux / macOS
```
Open `android-app/` in **Android Studio** and run on an emulator (default backend URL preconfigured as `https://10.0.2.2:8443`, editable on the Login screen).

---

## 🎨 UI/UX Design & Prototypes

The navigable **Figma** wireframes (Android Mobile App + Web SPA), basic **WCAG 2.1 AA** style guide, and static PNG backups are available for review:

- **Figma File (Read-only prototype & UI Kit):** [VulnFollowUp — Wireframes Móvil y Web (WCAG 2.1 AA)](https://www.figma.com/design/bPdtTW6Iyqj5imsm0QEHXn)
- **Static Backups (`docs/ui/`):**
  - Style Guide & WCAG 2.1 AA Tokens: [00_guia_estilo_wcag.png](./docs/ui/00_guia_estilo_wcag.png)
  - Android Mobile Wireframes (`M1`–`M5`): [`docs/ui/mobile/`](./docs/ui/mobile/)
  - Web SPA Wireframes (`W1`–`W4`): [`docs/ui/web/`](./docs/ui/web/)
- **Screen ↔ REST Endpoint Mapping:** [MAPEO_PANTALLAS_ENDPOINTS.md](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md)

---

## 📚 Milestone Report & Documentation Index

- **Milestone Technical Report (60–70% PDF):** [VulnFollowUp - Memoria Tecnica Hito Seguimiento (60-70%).pdf](./docs/VulnFollowUp%20-%20Memoria%20Tecnica%20Hito%20Seguimiento%20(60-70%25).pdf)
- **Use Cases & Flowcharts Specification:** [CASOS_DE_USO_Y_FLUJOS.md](./docs/api/CASOS_DE_USO_Y_FLUJOS.md)
- **ER Data Model & Dictionary:** [DIAGRAMA_ER.md](./database/DIAGRAMA_ER.md)
- **SGE / DORA BPMN Workflow:** [GESTION_PROVEEDORES_TIC_BPMN.md](./docs/sge/GESTION_PROVEEDORES_TIC_BPMN.md)
- **IPE II Business Plan, Budget & Minutes:** [`docs/ipe/`](./docs/ipe/)
- **English Executive Summary & Glossary:** [TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md](./docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md)
- **Digitalization & Sustainability Drafts:** [BORRADOR_DIGITALIZACION_DORA.md](./docs/digitalizacion/BORRADOR_DIGITALIZACION_DORA.md) · [BORRADOR_SOSTENIBILIDAD_ODS.md](./docs/sostenibilidad/BORRADOR_SOSTENIBILIDAD_ODS.md)
- **Development Activity Log:** [BITACORA.md](./BITACORA.md)
