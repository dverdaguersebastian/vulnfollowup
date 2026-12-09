# Diseño UI/UX, Accesibilidad WCAG 2.1 AA y Mapeo Pantalla ↔ Endpoint REST

- **Enlace Figma (prototipo navegable y guía de estilo):** https://www.figma.com/design/bPdtTW6Iyqj5imsm0QEHXn *(habilitar permiso de lectura público `"Anyone with the link → Can view"` desde Compartir en Figma)*
- **Issue / Tarea:** `#15` (`11. Wireframes Figma (App Móvil y Web, WCAG 2.1) y respaldo en docs/ui/`)
- **Módulos implicados:** Desarrollo de Interfaces (DI) y Programación Multimedia y Dispositivos Móviles (PMDM)

---

## 1. Estructura del Archivo Figma y Respaldo Estático (`docs/ui/`)

| Página en Figma | Contenido | Respaldo estático en repositorio |
| :--- | :--- | :--- |
| `01 · Guía de Estilo (WCAG 2.1 AA)` | Tokens de color con ratios de contraste, escala tipográfica (`Inter` + `JetBrains Mono`), badges duales y estados de foco/solo lectura | [00_guia_estilo_wcag.png](./00_guia_estilo_wcag.png) |
| `02 · App Móvil (Prototipo Hito 11-12)` | Flujo Android Material 3 (`390×844`) conectado mediante `ON_CLICK` desde `M1` | [M1](./mobile/M1_login_https.png) · [M2](./mobile/M2_listado_vulnerabilidades.png) · [M3](./mobile/M3_detalle_cve_cvss.png) · [M4](./mobile/M4_actualizar_estado_evidencia.png) · [M5](./mobile/M5_proveedores_tic_dora.png) |
| `03 · SPA Web Desktop (Prototipo)` | Flujo Web Desktop (`1440×900`) conectado mediante `ON_CLICK` desde `W1` | [W1](./web/W1_login_spa_web.png) · [W2](./web/W2_dashboard_vulnerabilidades.png) · [W3](./web/W3_detalle_remediacion.png) · [W4](./web/W4_proveedores_tic_dora.png) |

---

## 2. Guía de Estilo Básica y Criterios WCAG 2.1 AA

| Criterio / Token | Valor definido | Cumplimiento WCAG 2.1 AA |
| :--- | :--- | :--- |
| **Primario de acción** | `#1D4ED8` sobre `#FFFFFF` (texto blanco) | Ratio **6.7:1** (`≥ 4.5:1` texto normal) |
| **Texto principal / secundario** | `#0F172A` (**17.4:1**) y `#475569` (**7.5:1**) sobre `#FFFFFF` | Nivel **AAA** en lectura de tablas y formularios |
| **Severidad Crítica / Alta / Media / Baja** | `#991B1B`/`#FEE2E2` (**6.4:1**), `#9A3412`/`#FFEDD5` (**7.1:1**), `#854D0E`/`#FEF9C3` (**7.4:1**), `#166534`/`#DCFCE7` (**7.1:1**) | **1.4.1 Uso del color:** cada badge combina fondo/borde con símbolo (`▲`, `◆`, `●`, `✓`, `⚠`) y etiqueta textual |
| **Tipografía** | `Inter` (UI y lectura) + `JetBrains Mono` (identificadores CVE y vectores CVSS) | Legibilidad diferenciada para códigos técnicos |
| **Objetivos táctiles y foco** | Botones e inputs `≥ 48dp` en Android (`≥ 44px` en Web); anillo de foco `2px` (`#2563EB`) | **2.5.5 / 2.5.8** Tamaño de objetivo y **2.4.7** Foco visible |
| **Errores y solo lectura** | Mensajes descriptivos junto al campo (`⚠ ...`) y deshabilitación explícita para rol `VIEWER` | **3.3.1** Identificación de errores y control RBAC visual |

---

## 3. Correspondencia Pantalla ↔ Caso de Uso ↔ Endpoint REST (Memoria PDF)

### 3.1. App Móvil Android (`android-app/`)

| ID | Pantalla | Caso de Uso | Endpoint(s) REST | Roles RBAC | Tablas BD asociadas |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **M1** | Login HTTPS y Config URL Backend | CU1 / Auth | `POST /api/auth/login` | `ADMIN`, `ANALYST`, `VIEWER` | `users` |
| **M2** | Listado de Vulnerabilidades y Filtros | CU3 / CU5 | `GET /api/vulnerabilities` (filtros `severity`, `status`, `assetId`, `assignedToUserId`, `minScore`, `maxScore`), `GET /api/assets` | Todos (lectura) | `vulnerabilities`, `cvss_assessments`, `assets` |
| **M3** | Detalle CVE y Valoración CVSS | CU3 / CU4 / CU5 | `GET /api/vulnerabilities/{id}` | Todos (botón editar oculto en `VIEWER`) | `vulnerabilities`, `cvss_assessments`, `vulnerability_assets`, `remediation_comments` |
| **M4** | Actualizar Estado y Evidencia | CU4 | `PATCH /api/vulnerabilities/{id}/status` *(evidencia obligatoria)* | `ADMIN`, `ANALYST` (`403` para `VIEWER`) | `vulnerabilities`, `remediation_comments`, `audit_logs` |
| **M5** | Proveedores TIC y Activos (DORA) | SGE / DORA | `GET /api/providers`, `GET /api/providers/{id}/report`, `GET /api/assets` | Todos (lectura) | `tic_providers`, `assets`, `vulnerabilities` |

### 3.2. SPA Web Desktop (`desktop-client/`)

| ID | Pantalla | Caso de Uso | Endpoint(s) REST | Roles RBAC | Tablas BD asociadas |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **W1** | Login HTTPS y Selector de Sesión | Auth | `POST /api/auth/login` | `ADMIN`, `ANALYST`, `VIEWER` | `users` |
| **W2** | Dashboard Resumen y Tabla CVE | CU1 / CU3 / CU5 | `GET /api/dashboard/summary`, `GET /api/vulnerabilities`, `POST /api/vulnerabilities/import`, `POST /api/jobs/import`, `POST /api/jobs/report`, `GET /api/jobs/{jobId}` | Lectura todos; importación y jobs `ADMIN` / `ANALYST` | `vulnerabilities`, `cvss_assessments`, `assets`, `tic_providers`, `audit_logs` |
| **W3** | Detalle CVE, CVSS y Remediación | CU3 / CU4 / CU5 | `GET /api/vulnerabilities/{id}`, `POST /api/vulnerabilities/{id}/assessment`, `PATCH /api/vulnerabilities/{id}/status` | `ADMIN`, `ANALYST` (edición); `VIEWER` solo lectura | `vulnerabilities`, `cvss_assessments`, `remediation_comments`, `audit_logs` |
| **W4** | Proveedores TIC y Activos (SGE/DORA) | CU2 / SGE | `GET /api/providers`, `POST/PUT /api/providers`, `GET /api/providers/{id}/report`, `GET/POST/PUT /api/assets` | `POST/PUT /providers` solo `ADMIN`; consulta todos | `tic_providers`, `assets`, `vulnerabilities` |

---

## 4. Flujo de Navegación del Prototipo en Figma

- **Móvil:** `M1 (Login HTTPS)` → *"Iniciar sesión segura"* → `M2 (Listado CVEs)` → tarjeta `CVE-2024-3094` → `M3 (Detalle CVSS)` → *"Cambiar estado y añadir evidencia"* → `M4 (Remediación CU4)` → *"Guardar / Cancelar"* → `M3`. Desde la barra inferior (`BottomNavigation`) se alterna entre `CVEs (M2)`, `Activos / TIC (M5)` y `Cuenta (M1)`.
- **Web Desktop:** `W1 (Login SPA)` → *"Entrar al panel seguro"* → `W2 (Dashboard & CVEs)` → fila `CVE-2024-3094` → `W3 (Detalle y Remediación)` → *"Guardar estado"* → `W2`. La barra lateral fija navega entre `Dashboard (W2)`, `Detalle (W3)`, `Proveedores TIC (W4)` y `Cerrar sesión (W1)`.
