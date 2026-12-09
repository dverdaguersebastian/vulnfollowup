# Bloques de Aportación a la Memoria Técnica del Hito (60–70 % · 11/12/2026)

- **Proyecto Intermodular · 2.º DAM (Curso 2026–2027)** — Instituto Nebrija de Formación Profesional
- **Equipo:** Diego Verdaguer (`dverdaguersebastian`) y Dani Daroca (`danidaroca`)
- **Autor de estos bloques:** Dani Daroca (`danidaroca`) — Issue `#32` (*13. Memoria PDF del Hito*)
- **Módulos cubiertos en este documento:** Desarrollo de Interfaces (**DI**), Programación Multimedia y Dispositivos Móviles (**PMDM**), Sistemas de Gestión Empresarial (**SGE**), **IPE II** y **Ampliación de Inglés**

---

## 1. Diseño UI/UX Multiplataforma, Accesibilidad WCAG 2.1 AA y Mapeo REST

### 1.1. Prototipo Navegable en Figma y Criterios WCAG 2.1 AA
El diseño previo a la codificación de los clientes (`desktop-client/` y `android-app/`) se ha centralizado en un prototipo interactivo en **Figma** dividido en tres páginas (`01 · Guía de Estilo`, `02 · App Móvil` a `390×844` y `03 · SPA Web` a `1440×900`):

- **Enlace de consulta (modo lectura):** https://www.figma.com/design/bPdtTW6Iyqj5imsm0QEHXn
- **Contraste verificado (WCAG 1.4.3):** Texto principal `#0F172A` sobre `#FFFFFF` (**17.4:1**), secundario `#475569` (**7.5:1**), acción primaria `#1D4ED8` (**6.7:1**) y severidades `CRITICA` (**6.4:1**), `ALTA` (**7.1:1**), `MEDIA` (**7.4:1**) y `BAJA/CONFORME` (**7.1:1**).
- **Codificación visual dual (WCAG 1.4.1):** Ningún estado ni severidad depende únicamente del color; cada etiqueta combina color, borde e icono/símbolo textual (`▲ CRÍTICA`, `◆ ALTA`, `● MEDIA`, `✓ CONFORME`, `⚠ EN_RIESGO`).
- **Ergonomía táctil y teclado (WCAG 2.4.7 / 2.5.5 / 3.3.1):** Controles móviles `≥ 48×48 dp`, controles web `≥ 44 px`, anillo de foco visible de `2 px` (`#2563EB`) y errores de formulario textuales.

![Guía de Estilo WCAG 2.1 AA](./ui/00_guia_estilo_wcag.png)

### 1.2. Vistas Principales (Respaldo Estático en `docs/ui/`)
- **App Móvil Android (`docs/ui/mobile/`):** `M1` Login HTTPS y URL configurable, `M2` Listado filtrado de CVEs, `M3` Detalle técnico y vector CVSS, `M4` Transición de estado con evidencia obligatoria (CU4) y `M5` Consulta de proveedores TIC DORA.
- **SPA Web Desktop (`docs/ui/web/`):** `W1` Login HTTPS por roles, `W2` Dashboard analítico y tabla con 5 filtros Criteria API, `W3` Detalle CVSS v3.1/v4.0 + flujo de remediación y `W4` Gestión de proveedores TIC (`ADMIN`).

### 1.3. Correspondencia Pantalla ↔ Caso de Uso ↔ Endpoint REST ↔ RBAC

| ID | Pantalla | Caso de Uso | Endpoint(s) REST Consumidos | Roles Autorizados | Tablas BD |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **M1 / W1** | Login HTTPS y Selector Entorno | Auth | `POST /api/auth/login` | `ADMIN`, `ANALYST`, `VIEWER` | `users` |
| **M2** | Listado Móvil y Filtros Rápidos | CU3 / CU5 | `GET /api/vulnerabilities`, `GET /api/assets` | Todos (lectura) | `vulnerabilities`, `cvss_assessments`, `assets` |
| **W2** | Dashboard Web y Tabla Filtrada | CU1 / CU3 / CU5 | `GET /api/dashboard/summary`, `GET /api/vulnerabilities`, `POST /api/vulnerabilities/import`, `POST /api/jobs/import`, `POST /api/jobs/report`, `GET /api/jobs/{jobId}` | Lectura todos; importación y jobs `ADMIN`/`ANALYST` | `vulnerabilities`, `cvss_assessments`, `assets`, `tic_providers`, `audit_logs` |
| **M3 / W3** | Detalle CVE y Valoración CVSS | CU3 / CU4 / CU5 | `GET /api/vulnerabilities/{id}`, `POST /api/vulnerabilities/{id}/assessment` | Lectura todos; nueva valoración `ADMIN`/`ANALYST` | `vulnerabilities`, `cvss_assessments`, `vulnerability_assets`, `remediation_comments` |
| **M4 / W3** | Cambio de Estado con Evidencia | CU4 | `PATCH /api/vulnerabilities/{id}/status` | `ADMIN`, `ANALYST` (`403` a `VIEWER`) | `vulnerabilities`, `remediation_comments`, `audit_logs` |
| **M5 / W4** | Proveedores TIC e Informe DORA | CU2 / SGE | `GET /api/providers`, `POST/PUT /api/providers`, `GET /api/providers/{id}/report`, `GET/POST/PUT /api/assets` | `POST/PUT /providers` **solo `ADMIN`**; consulta todos | `tic_providers`, `assets`, `vulnerabilities` |

---

## 2. Módulo SGE / DORA: Gestión de Proveedores TIC y Proceso BPMN

Para cumplir el **Apartado 11.5 (SGE)** sin sobredimensionar el alcance técnico, la gobernanza de terceros TIC exigida por el Reglamento (UE) 2022/2554 (DORA) está integrada nativamente en el esquema relacional (`tic_providers` → `assets.provider_id` con `ON DELETE RESTRICT`) y expuesta mediante `TicProviderController` y `TicProviderServiceImpl`.

![Diagrama BPMN de Gestión de Proveedores TIC](./sge/proceso_proveedores_tic.svg)

- **Control RBAC estricto:** `GET /api/providers` y `GET /api/providers/{id}/report` están disponibles para cualquier usuario autenticado (`ADMIN`, `ANALYST`, `VIEWER`), mientras que `POST /api/providers` y `PUT /api/providers/{id}` exigen `ROLE_ADMIN` (devolviendo `403 Forbidden` a `ANALYST` y `VIEWER`).
- **Regla de negocio automática `"EN_RIESGO"`:** El motor DORA marca automáticamente al proveedor como `"EN_RIESGO"` cuando:
  1. Su fecha de revisión contractual ha vencido (`contract_review_date < LocalDate.now()`), **o**
  2. Su criticidad es `CRITICA` y alguno de sus activos asociados presenta vulnerabilidades en estado `ABIERTA` o `PENDIENTE_REMEDIACION` con severidad CVSS actual `CRITICA`.

---

## 3. Síntesis Ejecutiva de IPE II: Estrategia, Presupuesto, Forma Jurídica y Plan

Toda la documentación extendida reside en [`docs/ipe/`](./ipe/) (`VulnFollowUp - Plan de Negocio y Analisis Estrategico DAFO.pdf`, `Presupuesto_Viabilidad_VulnFollowUp.xlsx` y `Viabilidad_Forma_Juridica_Plan_y_Actas.md`):

1. **Propuesta de Valor y Competencia:** Micro-SaaS B2B que une gestión defensiva CVSS Base v3.1/v4.0 con supervisión contractual de proveedores TIC DORA, cubriendo el hueco entre escáneres costosos sin contexto contractual (*Tenable VM*), herramientas DevSecOps complejas (*OWASP DefectDojo*) y suites GRC corporativas inasumibles para pymes (*OneTrust TPRM*).
2. **Forma Jurídica (`S.L.`):** Constitución de una **Sociedad de Responsabilidad Limitada (`S.L.`)** al 50 % entre los dos socios promotores (**Diego Verdaguer** y **Dani Daroca**) con **3.000 €** de capital social, limitando la responsabilidad patrimonial frente a clientes del ámbito financiero y tributando al tipo reducido del 15 % en el Impuesto sobre Sociedades para entidades de nueva creación.
3. **Presupuesto y Punto de Equilibrio:**
   - **Inversión inicial (CAPEX):** **70 horas** totales a `35 €/h` = **2.450 €** (núcleo técnico de 50 h = `1.750 €`).
   - **Costes fijos mensuales (OPEX):** **60 €/mes** de infraestructura Cloud UE (`Docker + Nginx + MySQL 8 gestionado`) + `65 €/mes` de gestoría societaria (`125 €/mes` totales), con `0 €` en licencias propietarias gracias al stack Open Source.
   - **Monetización SaaS:** Planes *Starter* (`29 €/mes`), *Business* (`79 €/mes`) y *Enterprise* (`199 €/mes`), alcanzando el punto de equilibrio operativo con **~12 clientes activos** en el plan *Business*.
4. **Gobernanza del Equipo:** Reparto claro entre *Backend, Data & Security Lead* (Diego) y *Frontend/Mobile, SGE Process & Business Lead* (Dani), respaldado por 3 actas de seguimiento fechadas el `22/10/2026`, `26/11/2026` y `07/12/2026`.

---

## 4. Borrador Inicial de Inglés Técnico (`docs/english/`)

Se ha elaborado en [`docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md`](./english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md):
- **Executive Summary (1 página en inglés):** síntesis formal del problema regulatorio DORA, arquitectura cliente-servidor Spring Boot 3 + MySQL + React SPA + Android Kotlin sobre HTTPS, validación transaccional CVSS v3.1/v4.0, regla `"EN_RIESGO"` y modelo de negocio SaaS.
- **Bilingual Technical Glossary (32 términos EN ↔ ES):** estructurado en 4 dominios (*DORA Governance & ICT Third-Party Risk*, *Vulnerability Management & CVSS Scoring*, *Backend Architecture, Security & Persistence* y *Multiplatform Clients & Web Accessibility*).

---

## 5. Declaración de Uso Responsable de Inteligencia Artificial (Borrador Conjunto)

Durante el desarrollo del Hito de Seguimiento (60–70 %), el equipo ha empleado herramientas de asistencia por IA como apoyo de productividad bajo supervisión humana directa:
- **Usos realizados:** generación asistida de datos sintéticos coherentes con CVEs públicos (`data/`), apoyo en maquetación de wireframes accesibles WCAG 2.1 AA, estructuración de plantillas documentales (BPMN/IPE II) y verificación de casos borde en pruebas unitarias JUnit/MockMvc.
- **Validación y autoría del equipo:** todo el esquema relacional 3FN, las reglas de negocio DORA/CVSS, la seguridad RBAC/BCrypt y los esqueletos de clientes han sido revisados, ejecutados y verificados mediante suites automatizadas reproducibles (`./mvnw.cmd test`, `npm run build` y Gradle) sin incluir secretos ni código no comprendido por ambos integrantes.
