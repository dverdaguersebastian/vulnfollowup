# Viabilidad Económica, Forma Jurídica, Plan de Trabajo y Actas de Reunión — VulnFollowUp

- **Proyecto Intermodular · 2.º DAM · Curso 2026-2027** — Instituto Nebrija de Formación Profesional
- **Socios promotores:** Diego Verdaguer (`dverdaguersebastian`) y Dani Daroca (`danidaroca`)
- **Módulo:** Itinerario Personal para la Empleabilidad II (**IPE II**)
- **Hoja de cálculo asociada:** [Presupuesto_Viabilidad_VulnFollowUp.xlsx](./Presupuesto_Viabilidad_VulnFollowUp.xlsx)
- **Plan estratégico asociado:** [VulnFollowUp - Plan de Negocio y Analisis Estrategico DAFO.pdf](./VulnFollowUp%20-%20Plan%20de%20Negocio%20y%20Analisis%20Estrategico%20DAFO.pdf)

---

## 1. Resumen del Presupuesto, Costes y Precios SaaS

El detalle completo con fórmulas automáticas se encuentra en [Presupuesto_Viabilidad_VulnFollowUp.xlsx](./Presupuesto_Viabilidad_VulnFollowUp.xlsx) (pestañas `1_Costes_Desarrollo`, `2_Infraestructura_OPEX` y `3_Precios_SaaS_y_ROI`):

### 1.1. Inversión Inicial de Desarrollo (CAPEX — 70 h a 35 €/h)

| Bloque de Trabajo | Perfil | Responsable | Horas | Coste/h | Subtotal |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Arquitectura BD 3FN, DDL MySQL y Datasets | Backend & Data Lead | Diego | 14 h | 35,00 € | 490,00 € |
| Persistencia JPA, Validador CVSS, API HTTPS y Concurrencia | Backend & Security Lead | Diego | 22 h | 35,00 € | 770,00 € |
| Módulo Proveedores TIC (DORA/SGE) y Proceso BPMN | Full-Stack / SGE Lead | Diego & Dani | 8 h | 35,00 € | 280,00 € |
| Diseño UI/UX Accesible (Figma WCAG 2.1 AA) y Esqueleto Clientes | Frontend & Mobile Lead | Dani | 12 h | 35,00 € | 420,00 € |
| Clientes Completos (SPA Web + Android Offline) y Docker Compose | Frontend / DevOps Team | Dani & Diego | 8 h | 35,00 € | 280,00 € |
| Plan Estratégico IPE II, Documentación Inglés y QA | Business & QA Lead | Dani & Diego | 6 h | 35,00 € | 210,00 € |
| **Total Proyecto Completo (Núcleo técnico 50 h = 1.750 €)** | **Equipo Promotor** | **50 % / 50 %** | **70 h** | **35,00 €** | **2.450,00 €** |

### 1.2. Infraestructura Cloud, Licencias y Gastos Fijos (OPEX)

- **Infraestructura técnica Cloud UE (60,00 €/mes · 720,00 €/año):** VPS Docker + Nginx + Spring Boot (`28 €/mes`), instancia gestionada **MySQL 8** con copias diarias (`22 €/mes`) y dominio/DNS/WAF básico (`10 €/mes`).
- **Licencias de software (0,00 €/mes):** Uso de tecnologías Open Source sin coste por usuario (OpenJDK 21, Spring Boot 3, MySQL, React/Kotlin, Docker) y herramientas en tramo gratuito/educativo (GitHub, Figma Starter).
- **Gestoría fiscal/mercantil S.L. (65,00 €/mes · 780,00 €/año):** Total OPEX fijo = **125,00 €/mes** (`1.500,00 €/año`).

### 1.3. Tarifas Orientativas SaaS y Punto de Equilibrio

| Plan Comercial | Cuota Mensual | Alcance DORA | Proyección Año 1 | MRR Estimado |
| :--- | :---: | :--- | :---: | :---: |
| **Starter** | **29 €/mes** | Hasta 15 activos y 5 proveedores TIC | 8 clientes | 232 €/mes |
| **Business** *(Recomendado)* | **79 €/mes** | Hasta 60 activos, 20 proveedores, informes + App Android | 12 clientes | 948 €/mes |
| **Enterprise** | **199 €/mes** | Activos ilimitados y soporte prioritario en auditorías | 2 clientes | 398 €/mes |
| **Total Proyección Año 1** | — | **Punto de equilibrio alcanzado con ~12 clientes Business** | **22 clientes** | **1.578 €/mes (18.936 €/año)** |

---

## 2. Justificación de la Forma Jurídica Elegida (`S.L.`)

Para comercializar **VulnFollowUp** se elige la **Sociedad de Responsabilidad Limitada (`S.L.`)** participada al **50 %** por los dos socios promotores (**Diego Verdaguer** y **Dani Daroca**):

| Forma Jurídica Valorada | Decisión | Motivo Técnico, Fiscal y Mercantil |
| :--- | :---: | :--- |
| **Sociedad Limitada (`S.L.`)** | **ELEGIDA** | Limita la responsabilidad patrimonial de ambos socios al capital aportado (crítico al operar con software de cumplimiento DORA para proveedores del sector financiero), proyecta solvencia B2B para contratar con empresas y tributa por el Impuesto sobre Sociedades (tipo reducido del 15 % para entidades de nueva creación en los primeros ejercicios con base positiva). |
| **S.L. Unipersonal (`S.L.U.`)** | Descartada | Incompatible con la estructura real del equipo promotor (2 socios cofundadores). |
| **Autónomos / Comunidad de Bienes** | Descartada | Responsabilidad ilimitada y solidaria con el patrimonio personal de los socios ante cualquier reclamación contractual o incidente de servicio. |
| **Sociedad Anónima (`S.A.`)** | Descartada | Exige un capital social mínimo de 60.000 € y rigidez societaria desproporcionada para una microempresa SaaS naciente. |

- **Capital social inicial propuesto:** **3.000,00 €** (1.500 € por socio). Aunque la *Ley 18/2022 (Crea y Crece)* permite constituir una S.L. desde 1 €, aportar 3.000 € evita la obligación de reserva legal reforzada del 20 % y cubre íntegramente el colchón inicial de tesorería y gastos de constitución telemática vía **CIRCE / PAE** (Documento Único Electrónico).

---

## 3. Plan de Trabajo y Reparto de Roles

### 3.1. Definición de Roles del Equipo

- **Diego Verdaguer (`dverdaguersebastian`) — Backend, Data & Security Lead:** Diseño relacional 3FN y DDL MySQL (`database/`), datasets sintéticos CVEs (`data/`), persistencia JPA/Hibernate + Criteria API, validador CVSS v3.1/v4.0 e importador transaccional, API REST HTTPS/RBAC, concurrencia PSP y contenedorización Docker.
- **Dani Daroca (`danidaroca`) — Frontend/Mobile, SGE Process & Business Lead:** Prototipado accesible Figma WCAG 2.1 AA (`docs/ui/`), diagrama y flujo BPMN de proveedores TIC (`docs/sge/`), desarrollo de clientes SPA Web (`desktop-client/`) y App Android (`android-app/`), plan estratégico DAFO, presupuesto, forma jurídica y actas (`docs/ipe/`).

### 3.2. Cronograma por Fases (Curso 2026-2027)

| Fase | Periodo | Hitos Principales | Issues Asociadas | Estado a 07/12/2026 |
| :--- | :---: | :--- | :---: | :---: |
| **Fase 1 · Cimientos y BD** | Oct – Nov 2026 | Estructura repo, modelo E/R 3FN + `schema.sql`, datasets 20 CVEs, JPA Criteria API, DAFO y presupuesto/actas IPE II | `#1`, `#2`, `#3`, `#4`, `#7`, `#8` | **100 % Completada** |
| **Fase 2 · Hito 11 Dic (60-70 %)** | Nov – 11 Dic 2026 | `data.sql` + BCrypt + importador JSON, módulo SGE proveedores TIC + BPMN, wireframes Figma WCAG, API HTTPS/RBAC, concurrencia + Postman, esqueleto clientes y Memoria Hito | `#9`, `#10`, `#11`, `#12`, `#15`, `#31`, `#32` | **En curso** (`#9`, `#11`, `#15` cerradas) |
| **Fase 3 · Clientes y Docker** | Dic 2026 – Ene 2027 | CRUD Web completo, panel de remediación/VIEWER/i18n, proceso `ProcessBuilder`, Android completo + caché offline y `docker-compose.yml` | `#16`, `#17`, `#18`, `#20`, `#22` | Planificada |
| **Fase 4 · Docs, Inglés y Defensa** | Ene – Feb 2027 | Informes Digitalización/Sostenibilidad, API Docs/Glosario/Vídeo en inglés, Memoria final PDF y ensayo de defensa oral | `#23`, `#26`, `#29` | Planificada |

---

## 4. Actas de Reunión de Seguimiento

### Acta de Reunión n.º 1 — Arranque del Proyecto, Roles y Arquitectura Base
- **Fecha y hora:** 22 de octubre de 2026 · 16:00 – 17:00 h (Modalidad híbrida / GitHub)
- **Asistentes:** Diego Verdaguer (`dverdaguersebastian`) y Dani Daroca (`danidaroca`)
- **Orden del día:** (1) Elección de temática DORA, (2) Reparto de roles técnicos y transversales, (3) Estructura del repositorio.
- **Acuerdos adoptados:**
  1. Desarrollar **VulnFollowUp** enfocada exclusivamente en gestión defensiva de vulnerabilidades y proveedores TIC bajo el Reglamento DORA (sin escaneo ofensivo).
  2. Asignar a **Diego** el liderazgo de Base de Datos MySQL, Persistencia JPA y Backend Spring Boot (`Backend Lead`), y a **Dani** el liderazgo de Interfaces Web/Móvil, BPMN SGE y Plan de Negocio IPE II (`Frontend & Business Lead`).
  3. Crear la estructura modular del repositorio (`backend/`, `desktop-client/`, `android-app/`, `database/`, `data/`, `docs/`) con `.gitignore` estricto para excluir secretos y certificados (cerrando `#1`).

### Acta de Reunión n.º 2 — Reestructuración del Roadmap FP y Alcance del Hito 11/12
- **Fecha y hora:** 26 de noviembre de 2026 · 17:30 – 18:30 h
- **Asistentes:** Diego Verdaguer y Dani Daroca
- **Orden del día:** (1) Revisión de progreso en BD/JPA y PDF inicial de IPE II, (2) Ajuste del tablero GitHub Project `#2` para la pre-entrega del 11 de diciembre (mínimo 60 %).
- **Acuerdos adoptados:**
  1. Consolidar el tablero en tareas realistas agrupadas en 4 fases, fijando un alcance superior al 60 % para el 11 de diciembre (`Fase 1` + `Fase 2`).
  2. Ampliar `data/vulnerabilities.json` a **20 CVEs** coherentes (CVSS v3.1 y v4.0) e incluir el Maven Wrapper (`mvnw`) y H2 en memoria para garantizar reproducibilidad inmediata.
  3. Unificar criterios técnicos entre código e IPE II: actualizar en el documento estratégico DAFO la base de datos a **MySQL** y la forma jurídica a **Sociedad Limitada (`S.L.`)** de dos socios, manteniendo el módulo de proveedores TIC (`#11`).

### Acta de Reunión n.º 3 — Validación de Wireframes WCAG 2.1 AA, Módulo SGE/DORA y Cierre de IPE II
- **Fecha y hora:** 7 de diciembre de 2026 · 21:00 – 22:15 h
- **Asistentes:** Diego Verdaguer y Dani Daroca
- **Orden del día:** (1) Revisión del importador JSON transaccional (`#9`), (2) Validación de wireframes Figma y mapeo de endpoints (`#15`), (3) Cierre del módulo `/api/providers` + BPMN (`#11`) y entregables de IPE II (`#3` y `#4`).
- **Acuerdos adoptados:**
  1. Dar por validados el importador JSON con rollback atómico (`#9`), los endpoints `/api/providers` con regla automática `"EN_RIESGO"` y RBAC `ADMIN` junto al diagrama BPMN en `docs/sge/` (`#11`).
  2. Aprobar los wireframes navegables en Figma (`M1`–`M5` Android y `W1`–`W4` Web) con ratios WCAG 2.1 AA y su tabla de correspondencia pantalla ↔ endpoint en `docs/ui/` (`#15`).
  3. Aprobar el presupuesto definitivo en Excel (`Presupuesto_Viabilidad_VulnFollowUp.xlsx`), la constitución como `S.L.` con 3.000 € de capital social y priorizar a continuación la API HTTPS completa (`#10`) y el esqueleto de clientes (`#31`) antes del 11 de diciembre.
