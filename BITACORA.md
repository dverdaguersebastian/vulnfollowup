# 📓 Bitácora y Registro de Decisiones Técnicas - VulnFollowUp

**Proyecto Intermodular · 2.º DAM · Curso 2026-2027**  
**Centro:** Instituto Nebrija de Formación Profesional  
**Equipo:** Diego Verdaguer (`dverdaguersebastian`) y Dani Daroca (`danidaroca`)  
**Proyecto:** *VulnFollowUp* — Plataforma defensiva para gestionar y priorizar vulnerabilidades (Marco DORA)  

---

## 📌 Propósito de este documento y cómo usarlo en la defensa
Esta bitácora registra **qué se ha hecho en cada hito**, **por qué se eligió esa solución frente a otras alternativas** y **qué argumentos clave defender ante el tribunal**.

Da soporte directo a la rúbrica común del enunciado:
- **Bloque A · Memoria escrita (30 %):** Justificación de arquitectura, modelo de datos, decisiones técnicas y alternativas valoradas/descartadas (criterio *Excelente 9–10*).
- **Bloque B · Archivos y código (20 %):** Trazabilidad de cambios, estructura modular reproducible y pruebas automatizadas sin intervención manual.
- **Bloque C · Defensa oral (50 %):** Guion rápido por paso para responder con soltura durante los 20 min de exposición y 5 min de preguntas técnicas.
- **Módulo IPE II:** Evidencia real del plan de trabajo, reparto de responsabilidades y evolución del proyecto.

---

## 📋 Resumen Cronológico de Pasos

| Paso | Fecha | Hito / Tarea | Responsable | Issues | Estado | Módulos Implicados |
| :---: | :---: | :--- | :---: | :---: | :---: | :--- |
| **Paso 1** | 22/10/2026 | Estructura del repositorio, `.gitignore`, `README.md` y bitácora | Diego (`dverdaguersebastian`) | `#1` (`01.`) | **COMPLETADO** | AD, PSP, Transversales |
| **Paso 2** | 26/10/2026 | Modelo relacional 3FN, Diagrama E/R y Script DDL (con proveedores TIC en BD) | Diego (`dverdaguersebastian`) | `#2` (`02.`) | **COMPLETADO** | AD, SGE (en BD), PSP |
| **Paso 3** | 29/10/2026 | Carga inicial JSON, configuración JDBC, render E/R y primer documento IPE II | Diego & Dani | `#7` (`03.`), `#3` (`05.`) | **COMPLETADO** *(ampliado en Paso 5)* | AD, SGE (en BD), IPE II |
| **Paso 4** | 30/10/2026 | Capa de persistencia JPA/Hibernate, repositorios, Criteria API y guía de archivos | Diego (`dverdaguersebastian`) | `#8` (`04.`) | **COMPLETADO** | AD, PSP, SGE (en BD) |
| **Paso 5** | 26/11/2026 | Ajuste práctico de Roadmap FP (60 % el 11/12), 20 CVEs, filtro por responsable, agregaciones, `mvnw` y fix H2 | Diego (`dverdaguersebastian`) | `#1`, `#2`, `#7`, `#8` + Project `#2` | **COMPLETADO** | AD, PSP, SGE (en BD), IPE II |
| **Paso 6** | 07/12/2026 | Ajustes BD (`data.sql`, `.env.example`, BCrypt real), tipado JPA, validador CVSS e importador JSON transaccional | Diego (`dverdaguersebastian`) | `#9` (`07.`) | **COMPLETADO** | AD |
| **Paso 7** | 07/12/2026 | Wireframes navegables Figma (App Móvil y Web, WCAG 2.1 AA), respaldo estático en `docs/ui/` y mapeo pantalla ↔ endpoint | Dani (`danidaroca`) | `#15` (`11.`) | **COMPLETADO** | DI, PMDM |
| **Paso 8** | 07/12/2026 | Módulo Proveedores TIC (SGE/DORA): endpoints `/api/providers`, RBAC `ADMIN`, regla `"EN_RIESGO"` y BPMN en `docs/sge/` | Dani (`danidaroca`) & Diego (`dverdaguersebastian`) | `#11` (`09.`) | **COMPLETADO** | SGE, PSP |
| **Paso 9** | 07/12/2026 | Cierre completo de IPE II: corrección PDF DAFO (`S.L.` + `MySQL`), hoja Excel de presupuesto, forma jurídica, plan y 3 actas | Dani (`danidaroca`) | `#3` (`05.`), `#4` (`06.`) | **COMPLETADO** | IPE II |
| **Paso 10** | 07/12/2026 | Esqueleto compilable Clientes (`desktop-client/` + `android-app/`) y bloques de Memoria Hito + borrador Inglés (`docs/english/`) | Dani (`danidaroca`) | `#31` (`12.`), `#32` (`13.`) | **COMPLETADO** *(bloque Dani)* | DI, PMDM, Inglés |
| **Paso 11** | 08/12/2026 | API REST sobre HTTPS/SSL, Seguridad JWT + RBAC, DTOs validados (`@Valid`) y DAO JDBC (`DashboardJdbcDao`) | Diego (`dverdaguersebastian`) | `#10` (`08.`) | **COMPLETADO** | PSP, AD |
| **Paso 12** | 08/12/2026 | Concurrencia (`ExecutorService` + `ReentrantLock`) y Colección Postman + Entorno HTTPS | Diego (`dverdaguersebastian`) | `#12` (`10.`) | **COMPLETADO** | PSP |
| **Paso 13** | 09/12/2026 | Alineación final de compatibilidad clientes (`affectedAssets`, JWT puro, `usesCleartextTraffic=false`, proxy HTTPS Vite) y `/api/jobs` en docs | Dani (`danidaroca`) | `#31` (`12.`), `#32` (`13.`) | **COMPLETADO** | DI, PMDM |
| **Paso 14** | 09/12/2026 | Cierre Hito 11/12 (60–70 %): `README.md` EN completo, Memoria PDF única + 4 flujos, borradores Dig/Sost y validación Postman 28/28 + ZIP | Diego & Dani | `#32` (`13.`) | **COMPLETADO** | Todos |

---

## 🧭 Matriz Resumen de Decisiones Técnicas (Alternativas Valoradas y Descartadas)

> *Útil tanto para el apartado de justificación técnica de la Memoria (Bloque A) como para responder a preguntas del tribunal ("¿Por qué lo hicisteis así y no de otra forma?").*

| Decisión adoptada | Alternativa descartada | Por qué elegimos la opción adoptada |
| :--- | :--- | :--- |
| **Spring Boot 3 + Spring Data JPA / Hibernate** | JDBC puro con `PreparedStatement` manuales | Evita código repetitivo de mapeo fila-objeto en 7 entidades con relaciones N:M (`vulnerability_assets`) y 1:N (`cvss_assessments`), mantiene transacciones declarativas (`@Transactional`) y permite consultas dinámicas tipadas sin SQL concatenado. |
| **Criteria API (`JpaSpecificationExecutor`)** | Concatenación dinámica de strings SQL o múltiples métodos `findBy...` | Combinar 5 filtros opcionales (severidad, estado, activo, responsable y rango de puntuación) generaría decenas de métodos explosivos o riesgo de SQL Injection. `Specification` compone solo los `JOIN`/`WHERE` necesarios y fuerza parámetros seguros (`?`) y `distinct(true)`. |
| **MySQL en desarrollo/producción + H2 en tests** | Probar solo contra MySQL local o usar SQLite | Los tests `@DataJpaTest` con H2 en memoria se ejecutan de forma aislada y reproducible en cualquier PC sin levantar MySQL ni ensuciar datos reales, manteniendo compatibilidad sintáctica (`MODE=MySQL`). |
| **`tic_providers` integrado en BD y E/R (`assets.provider_id`)** | Módulo ERP separado con flujo BPMN y CRUD complejo | Adapta el alcance a un proyecto realista de 2.º DAM (50 h de núcleo técnico): cumple DORA vinculando cada activo crítico con su proveedor TIC y fecha de revisión contractual directamente en el modelo relacional, sin sobreingeniería. |
| **`@Enumerated(EnumType.STRING)` + `CHECK` SQL** | `@Enumerated(EnumType.ORDINAL)` (enteros 0, 1, 2...) | Si mañana se inserta un nuevo estado o rol en medio del enum, `ORDINAL` corrompería los datos existentes en BD; `STRING` hace legible la base de datos y coincide con las restricciones `CHECK` del DDL. |
| **Configuración externalizada (`${ENV_VAR:default}`) + hashes BCrypt** | Credenciales fijas o contraseñas en texto plano | Cumple el apartado 10 de seguridad del enunciado: no se suben contraseñas reales al repositorio público (solo plantilla `.env.example`) y las cuentas de demo utilizan hashes BCrypt reales (`BCryptPasswordEncoder`, coste 10). |
| **`AttributeConverter` (`CvssVersionConverter`)** | Mapear `version` como `String` libre o `@Enumerated(STRING)` | `@Enumerated(STRING)` guardaría `"V3_1"` y violaría el `CHECK (version IN ('3.1', '4.0'))`; un `String` perdería tipado seguro. El converter traduce automáticamente `CvssVersion.V3_1` ↔ `"3.1"`. |
| **Importador JSON con `@Transactional` + `DatasetImportException` (`RuntimeException`)** | Capturar errores fila a fila y hacer commit parcial, o usar `Exception` checked | Si el lote tiene un solo error CVSS o un activo inexistente, Spring revierte todos los `INSERT` previos (**rollback atómico**) y devuelve un informe detallado de errores acumulados. |
| **API REST *stateless* sobre HTTPS/SSL + JWT + RBAC** | Sesiones HTTP con cookie (`JSESSIONID`) o HTTP sin cifrar | Un único backend sirve tanto a la SPA Web como a la App Android sin estado en servidor; los tokens JWT firmados con HMAC-SHA256 expiran en 1 h y el keystore `PKCS12` local se externaliza fuera de Git. |
| **Coexistencia JPA + DAO JDBC puro (`JdbcTemplate`)** | Usar únicamente ORM también para métricas del dashboard | Cumple la doble exigencia de Acceso a Datos y evita hidratar entidades completas para calcular conteos y medias agregadas (`WHERE is_current = TRUE`) directamente en SQL. |
| **`ExecutorService` (pool fijo 4 hilos) + `ReentrantLock`** | `new Thread()` sin control o contadores sin sincronización | Reutiliza un pool acotado de hilos con nombre (`vulnfollowup-worker-N`) para tareas pesadas y protege invariantes compuestas de métricas compartidas evitando pérdidas de actualización por condiciones de carrera. |
| **Despliegue ligero con `docker-compose.yml`** | Instaladores nativos complejos (Electron / Tauri) | Permite levantar MySQL + Backend + SPA Web de forma reproducible en la defensa final y en el equipo del evaluador sin problemas de dependencias del sistema operativo. |

---

## 📝 Registro Detallado por Pasos

### 🔹 Paso 1: Estructura del repositorio, `.gitignore` y documentación base

- **Fecha:** 22 de octubre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#1` (*01. Estructura del repositorio, .gitignore y bitácora*)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** Acceso a Datos (AD), Programación de Servicios y Procesos (PSP), Transversales  

#### 1. Qué se ha hecho
1. Se creó la jerarquía de directorios siguiendo el apartado 12.3 del enunciado (`backend/`, `desktop-client/`, `android-app/`, `database/`, `data/`, `docs/` con subcarpetas `api/`, `english/`, `ipe/`, `digitalizacion/`, `sostenibilidad/`), usando `.gitkeep` para versionar carpetas inicialmente vacías.
2. Se configuró un `.gitignore` multiplataforma que excluye compilados Java/Maven (`target/`), dependencias Frontend (`node_modules/`), artefactos Android (`.gradle/`, `local.properties`, `*.apk`), archivos de IDEs/SO y **archivos sensibles** (`.env`, `*.pem`, `*.key`, `*.jks`, `*.keystore`).
3. Se redactó [`README.md`](./README.md) en inglés (estructura, visión DORA y enlace relativo a la bitácora) y se abrió este documento `BITACORA.md`.

#### 2. Por qué se tomó esta decisión
- Cumplir desde el día 1 con la organización exigida en el **Bloque B (35 % de la nota de archivos)** y evitar fugas accidentales de secretos o subida de binarios pesados al repositorio público (apartado 10 del enunciado).

#### 3. 🎤 Claves para defender este paso en la presentación
- *«Separamos desde el inicio backend, cliente web, app móvil, scripts SQL y datasets para que dos personas trabajen en paralelo sin pisarse archivos y cualquier evaluador encuentre todo a la primera».*
- *Si preguntan por seguridad en Git:* señalar las reglas de exclusión de `.env`, claves privadas y certificados en `.gitignore`.

---

### 🔹 Paso 2: Diseño del Modelo Relacional (3FN), Diagrama E/R y Script DDL

- **Fecha:** 26 de octubre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#2` (*02. Modelo E/R, Esquema SQL y Proveedores TIC en BD*)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** Acceso a Datos (AD), SGE (integrado en BD), Programación de Servicios y Procesos (PSP)  

#### 1. Qué se ha hecho
1. Se diseñó el modelo relacional normalizado en **Tercera Forma Normal (3FN)** documentado en [`database/DIAGRAMA_ER.md`](./database/DIAGRAMA_ER.md) y exportado visualmente en [`database/Diagrama_ER.png`](./database/Diagrama_ER.png).
2. Se escribió el script SQL DDL reproducible [`database/schema.sql`](./database/schema.sql) con **8 tablas**, claves primarias autoincrementales, claves foráneas, restricciones `CHECK` e índices de rendimiento (`idx_vulnerabilities_status`, `idx_cvss_score_severity`, `idx_assets_provider`, `idx_audit_created`):

| Tabla | Rol en el sistema | Relación clave e integridad |
| :--- | :--- | :--- |
| `users` | Cuentas `ADMIN`, `ANALYST`, `VIEWER` | `username` y `email` `UNIQUE`; `password_hash` BCrypt; `CHECK` en `role`. |
| `tic_providers` | Proveedores TIC externos (DORA) | `criticality` (`BAJA`..`CRITICA`), referencia contractual y `contract_review_date`. |
| `assets` | Activos técnicos (`API`, `BBDD`, etc.) | FK `provider_id -> tic_providers(id)` con `ON DELETE RESTRICT`. |
| `vulnerabilities` | Catálogo CVE / código interno y estado | Ciclo mínimo obligatorio (`ABIERTA`, `PENDIENTE_REMEDIACION`, `RESUELTA`, `CERRADA`); FK opcional a `users`. |
| `vulnerability_assets` | Tabla puente **N:M** | PK compuesta `(vulnerability_id, asset_id)` con `ON DELETE CASCADE`. |
| `cvss_assessments` | Valoraciones CVSS Base (`3.1` / `4.0`) | `vector_string`, `base_score` (`CHECK 0.0..10.0`), `severity` y FK `ON DELETE CASCADE`. |
| `remediation_comments` | Evidencias y cambios de estado (CU4/CU5) | Guarda `previous_status`, `new_status`, autor (`ON DELETE RESTRICT`) y comentario. |
| `audit_logs` | Auditoría de operaciones críticas | Traza usuario (`ON DELETE SET NULL`), acción, entidad, detalle e IP. |

#### 2. Por qué se tomó esta decisión
- **Integración práctica de Proveedores TIC (SGE):** En lugar de duplicar datos del proveedor en cada activo o construir un módulo ERP aparte, se modeló `tic_providers` con FK desde `assets`. Con `ON DELETE RESTRICT` impedimos borrar un proveedor si todavía soporta activos activos, y con `ON DELETE CASCADE` en `cvss_assessments`, `remediation_comments` y `vulnerability_assets` evitamos registros huérfanos si se elimina una vulnerabilidad.
- **Desacoplamiento de `cvss_assessments`:** Permite almacenar distintas valoraciones o conservar explícitamente los 3 datos obligatorios (versión `3.1`/`4.0`, vector Base y puntuación) separados de la descripción de la amenaza.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Por qué `vulnerability_assets` es una tabla intermedia?»* Porque una misma vulnerabilidad (como Log4Shell o XZ Utils) afecta a múltiples activos y un mismo activo puede tener varias vulnerabilidades abiertas (**relación N:M** exigida en el apartado 11.1).
- *«¿Dónde se refleja DORA en la base de datos?»* En `tic_providers` vinculado a `assets`, en `remediation_comments` (evidencias de remediación con estado anterior/nuevo) y en `audit_logs`.
- *«¿Por qué `ON DELETE RESTRICT` en `tic_providers` y `ON DELETE CASCADE` en `cvss_assessments`?»* Un proveedor tiene entidad propia y no debe desaparecer si hay activos asociados; una valoración CVSS no tiene sentido sin su vulnerabilidad padre.

---

### 🔹 Paso 3: Datasets iniciales JSON, configuración JDBC y avance de IPE II

- **Fecha:** 29 de octubre de 2026 *(ampliado y completado el 26/11/2026 en el Paso 5)*  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`) en datasets/BD y Dani Daroca (`danidaroca`) en el PDF de IPE II  
- **Issues asociadas:** `#7` (`03.`), `#3` (`05.`)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** Acceso a Datos (AD), SGE (en BD), IPE II  

#### 1. Qué se ha hecho
1. Se incorporó en [`data/`](./data/) el conjunto inicial de datos sintéticos y CVEs públicos desacoplados en JSON (ampliado en el Paso 5 para cumplir íntegramente el apartado 4.2 del enunciado):
   - [`data/providers.json`](./data/providers.json): 3 proveedores TIC (`HostingSur S.L.`, `CloudShield Iberia S.L.`, `FinData Backup S.A.`).
   - [`data/actives.json`](./data/actives.json): 5 activos tecnológicos (`API de pagos`, `Base de datos Clientes`, `Servidor de Aplicaciones Core`, `Portal Web Banca Empresas`, `Servicio de Auditoría y Logs`).
   - [`data/users.json`](./data/users.json): 3 cuentas de demostración (`ADMIN`, `ANALYST`, `VIEWER`) con hashes BCrypt.
   - [`data/vulnerabilities.json`](./data/vulnerabilities.json): **20 vulnerabilidades** (mezcla de CVEs públicos reales y registros sintéticos `VFU-2026-...`, versiones CVSS `3.1` y `4.0`, todos los estados y severidades).
2. Se añadió el script SQL de carga inicial idempotente (posteriormente consolidado en [`database/data.sql`](./database/data.sql) en el Paso 6) y se dejó un único fichero de configuración JDBC en `backend/src/main/resources/application.properties` (eliminando la copia duplicada que existía en `data/`).
3. Dani incorporó en [`docs/ipe/VulnFollowUp - Plan de Negocio y Analisis Estrategico DAFO.pdf`](./docs/ipe/VulnFollowUp%20-%20Plan%20de%20Negocio%20y%20Analisis%20Estrategico%20DAFO.pdf) el Lean Canvas, comparativa de 3 competidores, matriz DAFO y análisis CAME.

#### 2. Por qué se tomó esta decisión
- El Caso de Uso **CU1 (Preparar el entorno)** y el apartado 4.2 prohíben depender de introducir 20 registros a mano en la defensa: los ficheros JSON externos permiten arrancar cualquier entorno limpio de demostración en segundos, y mantener una única fuente de configuración en `backend/src/main/resources/application.properties` evita inconsistencias.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«Todos los datos de prueba son sintéticos o CVEs públicos documentados (como `CVE-2024-3094` o `CVE-2021-44228`); jamás escaneamos sistemas reales ni guardamos datos personales reales»* (cumplimiento del apartado 1 y 10).
- *«El fichero `vulnerabilities.json` incluye tanto CVSS v3.1 como v4.0 para demostrar la validación estricta de prefijo de vector (`CVSS:3.1/` vs `CVSS:4.0/`) y escala cualitativa»*.

---

### 🔹 Paso 4: Capa de Persistencia JPA/Hibernate, Repositorios y Filtrado Dinámico (Criteria API)

- **Fecha:** 30 de octubre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#8` (*04. Capa de Persistencia JPA/Hibernate y Filtros Criteria API*)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** Acceso a Datos (AD), Programación de Servicios y Procesos (PSP), SGE (en BD)  

#### 1. Qué se ha hecho
1. **Proyecto Maven (`backend/pom.xml`):** Spring Boot `3.3.4` con Java `21`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-json`, conector MySQL y H2 en ámbito `test`.
2. **Enums y Entidades ORM:** 7 enums (`Role`, `Criticality`, `Environment`, `AssetStatus`, `VulnerabilityStatus`, `CvssVersion`, `Severity`) y 7 entidades JPA alineadas columna por columna con `schema.sql`, con métodos helper de sincronización bidireccional (`addAsset`/`removeAsset`, `addCvssAssessment`, `addRemediationComment`) y `FetchType.LAZY` por defecto.
3. **Repositorios desacoplados:** 7 interfaces Spring Data JPA (`UserRepository`, `TicProviderRepository`, `AssetRepository`, `CvssAssessmentRepository`, `RemediationCommentRepository`, `AuditLogRepository`, `VulnerabilityRepository`) separadas de la lógica de negocio (`VulnerabilityService` / `VulnerabilityServiceImpl`).
4. **Filtrado dinámico con Criteria API:** `VulnerabilityFilter` (Java `record` inmutable con validación de rango `0.0–10.0`) y `VulnerabilitySpecification` para combinar de forma opcional **severidad**, **estado**, **activo afectado**, **responsable asignado** y **rango de puntuación Base**.
5. **Agregaciones y pruebas automatizadas:** Consultas JPQL agregadas para el dashboard (`countGroupedByStatus`, `countGroupedBySeverity`) y batería de pruebas en H2 (`VulnerabilityRepositoryTest`). Además, se creó [`EXPLICACION_ARCHIVOS.md`](./EXPLICACION_ARCHIVOS.md) como guía de estudio del código backend.

#### 2. Por qué se tomó esta decisión
- **Separación estricta DAO/Repositorio vs Servicio:** El apartado 11.1 exige repositorios separados de la lógica de negocio; así los controladores REST futuros (`#10`) hablarán con `VulnerabilityService` (que gestiona `@Transactional` y reglas como registrar `RemediationComment` al cambiar de estado) y no directamente con Hibernate.
- **Carga `LAZY` + `open-in-view=false`:** Evita el problema *N+1* y consultas ocultas durante la serialización HTTP, manteniendo el control exacto de cuándo se cargan relaciones.
- **Seguridad en `User.toString()`:** Se omitió `passwordHash` del `toString()` para que ningún log imprima hashes o datos sensibles.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«Si el tribunal pide explicar una consulta compleja (indicador Bloque C de Acceso a Datos):»* enseñar `VulnerabilitySpecification.filterBy(...)`: explicar cómo comprueba qué campos del `VulnerabilityFilter` no son nulos, añade solo los `JOIN` necesarios (`assets` para N:M, `cvssAssessments` para 1:N), activa `query.distinct(true)` para que una vulnerabilidad que afecta a 2 activos no salga duplicada, y parametriza todo con `CriteriaBuilder` para impedir **SQL Injection**.
- *«¿Por qué `VulnerabilityFilter` valida que `minScore <= maxScore` en su constructor compacto?»* Para aplicar *fail-fast* antes incluso de lanzar una consulta inútil a la base de datos.

---

### 🔹 Paso 5: Reestructuración del Roadmap FP, Correcciones Técnicas y Verificación de Tests

- **Fecha:** 26 de noviembre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issues / Tablero afectados:** Project `#2` (GitHub Roadmap), `#1`, `#2`, `#7`, `#8`  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Acceso a Datos (AD), Programación de Servicios y Procesos (PSP), SGE (en BD), IPE II  

#### 1. Qué se ha hecho
1. **Reorganización realista del Roadmap (GitHub Project `#2`):**
   - Se consolidaron las 30 microtareas iniciales en **18 tareas prácticas** adaptadas a 2.º DAM, organizadas en **4 Milestones** (`M1` Cimientos → `M4` Defensa Final en febrero de 2027).
   - Se simplificó el requisito de **Proveedores TIC (SGE)** integrándolo en el modelo E/R, BD (`tic_providers`) y consulta ligera en API en lugar de mantener un módulo ERP/BPMN aislado (cerrando `#5` y `#11` como no planificadas).
   - Se distinguió visualmente (campo `Entrega`, etiquetas y vista filtrada dedicada) el **alcance mínimo del 60 % para la pre-entrega del 11 de diciembre de 2026** (**12/18 tareas = 66,7 %**, **45h/70h = 64,3 %**).
2. **Corrección de bugs y huecos detectados en auditoría del repo:**
   - **Fix crítico en tests H2:** Se eliminó `spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect` de `backend/src/main/resources/application.properties` (estaba pisando al dialecto H2 de pruebas y haciendo fallar todos los tests con `engine=InnoDB` en H2).
   - **Completado de `data/` y `database/seed_initial.sql`:** Ampliado `vulnerabilities.json` de 1 a **20 registros coherentes**, `providers.json` a 3, `actives.json` a 5, creado `users.json` (3 roles con hash BCrypt), añadido `seed_initial.sql` y eliminado el `data/application.properties` obsoleto.
   - **Completado de filtros y agregaciones:** Añadido el filtro faltante por responsable (`assignedToUserId`) en `VulnerabilityFilter` y `VulnerabilitySpecification`, más `countGroupedByStatus` / `countGroupedBySeverity` en `VulnerabilityRepository` y `VulnerabilityService`.
   - **Reproducibilidad y documentación:** Generado **Maven Wrapper** (`backend/mvnw`, `backend/mvnw.cmd`), añadido `InitialDatasetsIntegrityTest` (valida automáticamente los 4 JSON y la coherencia CVSS v3.1/v4.0) y corregidos todos los enlaces locales absolutos (`file:///c:/...`) a rutas relativas en `README.md` y `EXPLICACION_ARCHIVOS.md`.

#### 2. Por qué se tomó esta decisión
- Al ejecutar la suite Maven por primera vez se detectó que el dialecto MySQL forzado rompía los tests en H2, y que `vulnerabilities.json` solo tenía 1 entrada frente al mínimo de 20 exigido por el enunciado. Corregirlo antes de programar los endpoints REST (`#9` y `#10`) garantiza construir la API sobre una base probada y reproducible con `./mvnw.cmd test` en cualquier ordenador del profesorado (**Bloque B: "El entregable funciona de forma inmediata y reproducible"**).

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Cómo garantizáis que el proyecto compila y pasa sus pruebas en el equipo del tribunal sin instalar Maven?»* Incluimos el **Maven Wrapper (`mvnw` / `mvnw.cmd`)** y una base H2 en memoria para tests, además de `InitialDatasetsIntegrityTest` que valida automáticamente que los 20 CVEs cumplen la escala CVSS del estándar.
- *«¿Por qué organizasteis el proyecto en 18 tareas con un hito del 66,7 % el 11 de diciembre?»* Aplicamos gestión ágil adaptada al calendario real de 2.º DAM, priorizando el núcleo funcional extremo a extremo (BD + API REST + SPA Web) antes de añadir la app Android y la memoria final.

---

### 🔹 Paso 6: Ajustes de BD (`data.sql`, `.env.example`, BCrypt real), Tipado JPA e Importador JSON Transaccional

- **Fecha:** 7 de diciembre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#9` (*07. Ajustes BD (data.sql, .env.example, BCrypt) e Importador JSON transaccional*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Acceso a Datos (AD)  

#### 1. Qué se ha hecho
1. **Seguridad y entorno reproducible:**
   - Añadida la dependencia `spring-security-crypto` en [`backend/pom.xml`](./backend/pom.xml) (sin activar aún filtros web HTTP).
   - Creado [`.env.example`](./.env.example) en la raíz con las variables externalizadas de `application.properties` y las credenciales de demostración documentadas (`Admin1234!`, `Analyst1234!`, `Viewer1234!`), verificando que `.gitignore` excluye `.env` y `*.p12`.
   - Sustituidos los hashes BCrypt ficticios de [`data/users.json`](./data/users.json) y consolidado [`database/data.sql`](./database/data.sql) (reemplazando `seed_initial.sql`) con hashes reales generados con `BCryptPasswordEncoder(10)`.
2. **Endurecimiento del esquema SQL y tipado JPA:**
   - En [`database/schema.sql`](./database/schema.sql) y entidades JPA: `assets.name` ahora es `UNIQUE`, `cvss_assessments` incorpora `is_current` (`BOOLEAN NOT NULL DEFAULT TRUE`) y `remediation_comments` valida `previous_status` y `new_status` con `CHECK` SQL y enum `VulnerabilityStatus`.
   - Creado [`CvssVersionConverter`](./backend/src/main/java/es/nebrija/vulnfollowup/model/converter/CvssVersionConverter.java) (`@Converter(autoApply = true)`) para mapear `CvssVersion` (`V3_1` / `V4_0`) a `'3.1'` / `'4.0'` en BD sin perder seguridad de tipos.
3. **Validador CVSS e Importador JSON Transaccional:**
   - Creado [`CvssValidator`](./backend/src/main/java/es/nebrija/vulnfollowup/service/validation/CvssValidator.java) para validar sintaxis oficial completa de vectores Base CVSS v3.1 y v4.0, prefijo, rango `[0.0, 10.0]` con 1 decimal y coherencia exacta con `Severity`.
   - Creado [`VulnerabilityImportService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportService.java) con `@Transactional(rollbackFor = Exception.class)`, DTOs desacoplados (`VulnerabilityImportDto`, `CvssImportDto`, `ImportReport`) y `DatasetImportException` (`RuntimeException`) para garantizar rollback atómico completo e informe de errores ante cualquier fallo, manteniendo idempotencia frente a CVEs ya existentes.
4. **Verificación automatizada (23/23 tests en verde):**
   - [`SchemaValidationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/database/SchemaValidationTest.java) valida `database/schema.sql` bajo `hibernate.ddl-auto=validate`.
   - [`VulnerabilityImportServiceTest`](./backend/src/test/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportServiceTest.java) prueba la importación real de los 20 CVEs, la idempotencia en re-ejecución y el rollback completo ante error CVSS o activo inexistente.
   - [`VulnerabilityServiceTest`](./backend/src/test/java/es/nebrija/vulnfollowup/service/VulnerabilityServiceTest.java) valida con Mockito todas las operaciones de `VulnerabilityServiceImpl`.
   - [`InitialDatasetsIntegrityTest`](./backend/src/test/java/es/nebrija/vulnfollowup/data/InitialDatasetsIntegrityTest.java) verifica además con `BCryptPasswordEncoder` las contraseñas reales de `data/users.json`.

#### 2. Por qué se tomó esta decisión
- **Rollback real verificable:** Usar `DatasetImportException` (subclase de `RuntimeException`) junto con `rollbackFor = Exception.class` y ejecutar `VulnerabilityImportServiceTest` sin `@Transactional` en el propio test demuestra que la transacción real del servicio revierte las inserciones previas ante cualquier registro inválido.
- **`ddl-auto=validate` probado en CI/local:** `SchemaValidationTest` detecta al instante cualquier desfase de nombres, restricciones o tipos entre `schema.sql` y las entidades JPA antes de desplegar sobre MySQL real.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Cómo garantizáis que una importación masiva con un registro corrupto no deja la base de datos a medias?»* Enseñando `VulnerabilityImportService`: cada lote corre bajo `@Transactional(rollbackFor = Exception.class)` y acumula todos los errores del JSON; si hay cualquier fallo (sintaxis CVSS, incoherencia puntuación-severidad o activo inexistente), lanza `DatasetImportException` (`RuntimeException`) revirtiendo toda la transacción y devolviendo el listado exacto de errores.
- *«¿Por qué creasteis `CvssVersionConverter` en vez de `@Enumerated(EnumType.STRING)`?»* Porque en Java un enum no puede llamarse `3.1`, así que `@Enumerated(STRING)` guardaría `"V3_1"` y violaría el `CHECK` SQL; el `AttributeConverter` conserva tipado fuerte en Java y valores estándar `'3.1'`/`'4.0'` en SQL.

---

### 🔹 Paso 7: Wireframes Figma (App Móvil y Web, WCAG 2.1 AA), Respaldo Estático y Mapeo de Endpoints

- **Fecha:** 7 de diciembre de 2026  
- **Responsable:** Dani Daroca (`danidaroca`)  
- **Issue asociada:** `#15` (*11. Wireframes Figma (App Móvil y Web, WCAG 2.1) y respaldo en docs/ui/*)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** Desarrollo de Interfaces (DI), Programación Multimedia y Dispositivos Móviles (PMDM)  

#### 1. Qué se ha hecho
1. **Prototipo navegable y Guía de Estilo en Figma:** Creado el archivo con 3 páginas (`01 · Guía de Estilo (WCAG 2.1 AA)`, `02 · App Móvil (Prototipo Hito 11-12)` con pantallas `M1`–`M5` a `390×844` y `03 · SPA Web Desktop (Prototipo)` con pantallas `W1`–`W4` a `1440×900`) y transiciones interactivas (`ON_CLICK`).
2. **Criterios de accesibilidad WCAG 2.1 AA:** Paleta de alto contraste (`≥ 6.4:1` en severidades y `17.4:1` en texto principal), codificación dual color + símbolo/texto (WCAG 1.4.1), áreas táctiles `≥ 48dp` en móvil y `≥ 44px` en web, foco visible (`2px`) y mensajes de error textuales.
3. **Respaldo estático y documentación:** Exportadas las 10 capturas PNG en [`docs/ui/`](./docs/ui/) (`00_guia_estilo_wcag.png`, `mobile/`, `web/`), añadido el documento [`docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md`](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md) con la correspondencia pantalla ↔ caso de uso ↔ endpoint REST ↔ rol RBAC y actualizada la sección `UI/UX Design & Prototypes` en [`README.md`](./README.md).

#### 2. Por qué se tomó esta decisión
- Diseñar primero los flujos de **App Móvil** (`M1`–`M5`) y **SPA Web** (`W1`–`W4`) alineados con los endpoints del backend (`#10` y `#11`) y con la regla DORA de proveedores TIC evita retrabajos en la fase de implementación de clientes (`#31`, `#16`, `#17`, `#20`) y asegura la accesibilidad WCAG 2.1 AA desde el diseño.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Cómo garantizáis la accesibilidad WCAG 2.1 AA para daltonismo y lectura en móvil?»* Mostrando la guía de estilo (`docs/ui/00_guia_estilo_wcag.png`): ningún estado o severidad depende solo del color (cada badge combina fondo/borde con símbolo y texto), todos los contrastes superan `4.5:1` y los botones móviles cumplen `≥ 48dp`.

---

### 🔹 Paso 8: Módulo Proveedores TIC (SGE/DORA): Endpoints API, Regla `"EN_RIESGO"`, RBAC y BPMN

- **Fecha:** 7 de diciembre de 2026  
- **Responsable:** Dani Daroca (`danidaroca`) & Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#11` (*09. Módulo Proveedores TIC (SGE/DORA): Endpoints API, Regla de Negocio y BPMN*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Sistemas de Gestión Empresarial (SGE), Programación de Servicios y Procesos (PSP)  

#### 1. Qué se ha hecho
1. **Diagrama y documentación BPMN (`docs/sge/`):**
   - Modelo estándar BPMN 2.0 XML ([`docs/sge/proceso_proveedores_tic.bpmn`](./docs/sge/proceso_proveedores_tic.bpmn)), diagrama visual vectorial ([`docs/sge/proceso_proveedores_tic.svg`](./docs/sge/proceso_proveedores_tic.svg)) y guía detallada ([`docs/sge/GESTION_PROVEEDORES_TIC_BPMN.md`](./docs/sge/GESTION_PROVEEDORES_TIC_BPMN.md)) cubriendo alta, evaluación de criticidad DORA, contrato, revisión periódica y ciclo de mitigación.
2. **Capa Web, Seguridad RBAC y Servicio DORA (`backend/`):**
   - Añadidos `spring-boot-starter-web`, `spring-boot-starter-security` y `spring-security-test` en [`backend/pom.xml`](./backend/pom.xml).
   - Implementados [`TicProviderService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/TicProviderService.java) y [`TicProviderServiceImpl`](./backend/src/main/java/es/nebrija/vulnfollowup/service/impl/TicProviderServiceImpl.java) con DTOs tipados en `dto/provider/` y la regla de negocio DORA que marca un proveedor como `"EN_RIESGO"` si tiene `contract_review_date` vencida o criticidad `CRITICA` con vulnerabilidades `CRITICA` abiertas (`ABIERTA` / `PENDIENTE_REMEDIACION`).
   - Expuesto [`TicProviderController`](./backend/src/main/java/es/nebrija/vulnfollowup/controller/TicProviderController.java) (`GET /api/providers`, `POST/PUT /api/providers`, `GET /api/providers/{id}/report`) con [`RbacSecurityConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/security/RbacSecurityConfig.java) y [`DatabaseUserDetailsService`](./backend/src/main/java/es/nebrija/vulnfollowup/security/DatabaseUserDetailsService.java) restringiendo `POST`/`PUT` exclusivamente a `ADMIN` (`403` para `ANALYST` y `VIEWER`, `401` sin autenticar).
3. **Verificación automatizada (30/30 tests en verde):**
   - [`TicProviderServiceTest`](./backend/src/test/java/es/nebrija/vulnfollowup/service/TicProviderServiceTest.java) (4 tests unitarios de regla `"EN_RIESGO"` y validaciones) y [`TicProviderControllerTest`](./backend/src/test/java/es/nebrija/vulnfollowup/controller/TicProviderControllerTest.java) (3 tests MockMvc con roles reales en H2).

#### 2. Por qué se tomó esta decisión
- Separar los endpoints de `/api/providers` en DTOs específicos evita serializar entidades JPA con carga `LAZY` (coherente con `open-in-view=false`) y permite reutilizar `RbacSecurityConfig` cuando se incorpore el filtro JWT + HTTPS en `#10`.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Cómo evaluáis automáticamente el riesgo DORA de un proveedor TIC?»* Enseñando `TicProviderServiceImpl.computeDoraRiskReasons(...)`: combina la revisión contractual (`contractReviewDate < hoy`) con el estado de vulnerabilidades críticas pendientes sobre sus activos asociados, sin depender de un módulo ERP aislado.

---

### 🔹 Paso 9: Cierre Integral de IPE II (Ajuste PDF DAFO, Presupuesto Excel, Forma Jurídica, Plan y Actas)

- **Fecha:** 7 de diciembre de 2026  
- **Responsable:** Dani Daroca (`danidaroca`)  
- **Issues asociadas:** `#3` (*05. IPE II: Lean Canvas, competencia y DAFO*) y `#4` (*06. IPE II: Presupuesto, forma jurídica, actas y plan de trabajo*)  
- **Estado:** ✅ Completado  
- **Módulos implicados:** IPE II  

#### 1. Qué se ha hecho
1. **Corrección y consolidación del PDF estratégico (`#3`):** Actualizado [`docs/ipe/VulnFollowUp - Plan de Negocio y Analisis Estrategico DAFO.pdf`](./docs/ipe/VulnFollowUp%20-%20Plan%20de%20Negocio%20y%20Analisis%20Estrategico%20DAFO.pdf) sustituyendo `PostgreSQL` por **`MySQL`** y `S.L.U.` por **`Sociedad de Responsabilidad Limitada (S.L.)`** constituida por los dos socios promotores (`Diego Verdaguer` y `Dani Daroca`), manteniendo la referencia activa a la regla DORA `"EN_RIESGO"`.
2. **Hoja de cálculo de presupuesto y ROI (`#4`):** Creado [`docs/ipe/Presupuesto_Viabilidad_VulnFollowUp.xlsx`](./docs/ipe/Presupuesto_Viabilidad_VulnFollowUp.xlsx) con fórmulas dinámicas en 3 hojas (`1_Costes_Desarrollo` 70 h a 35 €/h, `2_Infraestructura_OPEX` 60 €/mes cloud + gestoría y `3_Precios_SaaS_y_ROI` para los planes de 29 €, 79 € y 199 €/mes).
3. **Forma jurídica, plan de trabajo y actas (`#4`):** Redactado [`docs/ipe/Viabilidad_Forma_Juridica_Plan_y_Actas.md`](./docs/ipe/Viabilidad_Forma_Juridica_Plan_y_Actas.md) con la comparativa jurídica de la `S.L.`, el reparto de roles por fases y **3 actas de reunión de seguimiento** (`22/10/2026`, `26/11/2026` y `07/12/2026`).

#### 2. Por qué se tomó esta decisión
- Alinear al 100 % la memoria económica y mercantil de IPE II con la arquitectura real del código (`MySQL`, 2 socios cofundadores en `S.L.`, 70 h totales / 50 h de núcleo técnico) evita contradicciones ante el tribunal durante la defensa cruzada entre módulos técnicos y transversales.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Por qué una S.L. y no autónomos o S.L.U.?»* Porque somos dos socios promotores al 50 % y comercializamos software de cumplimiento normativo DORA para proveedores del sector financiero, donde limitar la responsabilidad patrimonial al capital social (3.000 €) es indispensable.

---

### 🔹 Paso 10: Esqueletos Compilables de Clientes (`desktop-client/` y `android-app/`) y Bloques de Memoria del Hito + Inglés

- **Fecha:** 7 de diciembre de 2026  
- **Responsable:** Dani Daroca (`danidaroca`)  
- **Issues asociadas:** `#31` (*12. Esqueleto funcional Clientes*) y `#32` (*13. Memoria PDF del Hito, Casos de Uso, README EN y Entrega ZIP*)  
- **Estado:** 🔄 Avance completado en la parte de Dani *(pendiente integración E2E contra `POST /api/auth/login` y `GET /api/vulnerabilities` cuando se cierre `#10`)*  
- **Módulos implicados:** Desarrollo de Interfaces (DI), Programación Multimedia y Dispositivos Móviles (PMDM), Ampliación de Inglés  

#### 1. Qué se ha hecho
1. **Esqueleto compilable SPA Web (`desktop-client/`):** Aplicación **React 19 + TypeScript + Vite** con estilo WCAG 2.1 AA, pantalla de Login HTTPS con URL configurable y selectores rápidos para los 3 roles (`ADMIN`, `ANALYST`, `VIEWER`), soporte para `POST /api/auth/login` (con *fallback* temporal HTTP Basic contra `/api/providers` hasta que `#10` publique JWT) y vistas iniciales de listado de vulnerabilidades y proveedores TIC con estados de carga, vacío y error.
2. **Esqueleto compilable App Android (`android-app/`):** Proyecto **Android (Kotlin + Jetpack Compose Material 3)** con Gradle Wrapper incluido, configuración editable de URL (`https://10.0.2.2:8443`), Login contra `/api/auth/login` (aceptando TLS autofirmado local únicamente en modo `DEBUG`), listado con pestañas (`CVEs` y `Proveedores TIC`), estados de carga/error/reintento y test unitario JVM de parseo JSON.
3. **Bloques de Dani para la Memoria del Hito e Inglés (`#32`):**
   - Creado [`docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md`](./docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md) con el *Executive Summary* en inglés y un glosario técnico bilingüe de **32 términos**.
   - Creado [`docs/MEMORIA_HITO_BLOQUE_DANI.md`](./docs/MEMORIA_HITO_BLOQUE_DANI.md) consolidando UI/UX WCAG + tabla pantalla ↔ endpoint, módulo SGE/BPMN, síntesis IPE II y borrador de declaración de uso responsable de IA.

#### 2. Por qué se tomó esta decisión
- Separar la entrega de `#31` y `#32` en commits progresivos permite dejar ambos clientes compilables y toda la parte documental de Dani lista con antelación al hito del 11/12, de modo que en cuanto `#10` exponga HTTPS + `POST /api/auth/login` + `GET /api/vulnerabilities` solo reste verificar la conexión extremo a extremo.

---

---

### 🔹 Paso 11: API REST sobre HTTPS/SSL, Seguridad JWT/RBAC, DTOs y DAO JDBC

- **Fecha:** 8 de diciembre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#10` (*08. API REST Spring Boot sobre HTTPS/SSL, Seguridad RBAC, DTOs y DAO JDBC*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Programación de Servicios y Procesos (PSP), Acceso a Datos (AD)  

#### 1. Qué se ha hecho
1. **HTTPS/SSL local y configuración externalizada:**
   - Añadidos `spring-boot-starter-web`, `spring-boot-starter-security`, `jjwt` (`0.12.6`) y `spring-security-test` en [`backend/pom.xml`](./backend/pom.xml).
   - Configurado HTTPS en el puerto `8443` mediante keystore `PKCS12` (`server.ssl.*` externalizado en [`application.properties`](./backend/src/main/resources/application.properties) y desactivado en [`application-test.properties`](./backend/src/test/resources/application-test.properties) para tests), actualizando [`.env.example`](./.env.example).
2. **Seguridad unificada Spring Security 6 + JWT + RBAC (`security/`):**
   - Implementados [`CustomUserDetailsService`](./backend/src/main/java/es/nebrija/vulnfollowup/security/CustomUserDetailsService.java), [`JwtService`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtService.java) (HMAC-SHA256, expiración corta 1 h), [`JwtAuthenticationFilter`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtAuthenticationFilter.java) y [`SecurityConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java) (`STATELESS`, CORS parametrizado, compatibilidad HTTP Basic + JWT Bearer, respuestas JSON `401`/`403` y matriz RBAC completa incluyendo `/api/providers/**` solo `ADMIN` en escritura y `VIEWER` solo lectura).
   - Reconciliadas las clases temporales previas (`RbacSecurityConfig`, `DatabaseUserDetailsService`, `RestExceptionHandler`) en la configuración unificada.
3. **DAO JDBC puro y Auditoría:**
   - Creado [`DashboardJdbcDao`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDao.java) con `JdbcTemplate` para calcular conteos, media Base CVSS y agrupaciones filtrando evaluaciones vigentes (`is_current = TRUE`).
   - Creados [`AuditLogService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/AuditLogService.java) y [`AssetService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/AssetService.java), además de ampliar [`VulnerabilityServiceImpl`](./backend/src/main/java/es/nebrija/vulnfollowup/service/impl/VulnerabilityServiceImpl.java) con mapeo transaccional a DTOs (alineados con `desktop-client/` y `android-app/`), rotación de `isCurrent` y auditoría en `audit_logs`.
4. **DTOs `@Valid`, `@RestControllerAdvice` y Controladores REST (`web/`):**
   - Creado [`GlobalExceptionHandler`](./backend/src/main/java/es/nebrija/vulnfollowup/web/advice/GlobalExceptionHandler.java) para normalizar errores `400`, `401`, `403`, `404` y `409`.
   - Expuestos los controladores: [`AuthController`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AuthController.java) (`POST /api/auth/login`), [`AssetController`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AssetController.java) (`GET/POST/PUT /api/assets`), [`VulnerabilityController`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/VulnerabilityController.java) (`GET/POST /api/vulnerabilities`, `GET /{id}`, `PATCH /{id}/status`, `POST /{id}/assessment`, `POST /import`) y [`DashboardController`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/DashboardController.java) (`GET /api/dashboard/summary`).
5. **Verificación automatizada (36/36 tests en verde):**
   - Añadidos [`DashboardJdbcDaoTest`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDaoTest.java) y [`ApiSecurityAndEndpointsIntegrationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/web/ApiSecurityAndEndpointsIntegrationTest.java) (`MockMvc` + JWT + RBAC + rollback en importación multipart), junto a los 7 tests de [`TicProviderControllerTest`](./backend/src/test/java/es/nebrija/vulnfollowup/controller/TicProviderControllerTest.java) y [`TicProviderServiceTest`](./backend/src/test/java/es/nebrija/vulnfollowup/service/TicProviderServiceTest.java).

#### 2. Por qué se tomó esta decisión
- **Identidad extraída del JWT (`Authentication`), nunca del body JSON:** En `PATCH /api/vulnerabilities/{id}/status` y en los logs de auditoría se resuelve el autor desde el token verificado por `JwtAuthenticationFilter` para impedir suplantaciones de identidad.
- **DTOs mapeados dentro de `@Transactional`:** Con `spring.jpa.open-in-view=false`, transformar las entidades a DTOs dentro de la capa de servicio evita `LazyInitializationException` y mantiene el aislamiento estricto entre capas.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Cómo protegéis las comunicaciones y las rutas según el rol?»* El servidor opera sobre **HTTPS/SSL (TLS con keystore PKCS12)**, emite tokens JWT firmados con HMAC-SHA256 de vida corta y valida el rol en servidor mediante `SecurityFilterChain`: un usuario `VIEWER` puede consultar (`GET`), un `ANALYST` puede gestionar activos/vulnerabilidades pero recibe `403` en `POST/PUT /api/providers` (solo `ADMIN`).
- *«¿Dónde combináis JPA con JDBC en el backend?»* El catálogo, filtros dinámicos Criteria API y transacciones ACID usan JPA/Hibernate, mientras que `DashboardJdbcDao` usa `JdbcTemplate` con SQL nativo agregado para el endpoint `/api/dashboard/summary`.

---

### 🔹 Paso 12: Concurrencia (`ExecutorService` + Recurso Protegido con `ReentrantLock`) y Colección Postman

- **Fecha:** 8 de diciembre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`)  
- **Issue asociada:** `#12` (*10. Concurrencia (ExecutorService + recurso protegido) y Colección Postman*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Programación de Servicios y Procesos (PSP)  

#### 1. Qué se ha hecho
1. **Ejecución asíncrona con `ExecutorService` (`concurrency/`):**
   - Creada [`ConcurrencyConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyConfig.java) definiendo el bean `vulnTaskExecutor` (`Executors.newFixedThreadPool(4)` con hilos `vulnfollowup-worker-N` y apagado ordenado `destroyMethod = "shutdown"`).
   - Creado [`AsyncTaskService`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/AsyncTaskService.java) para ejecutar importaciones JSON (`IMPORT_JSON`) e informes resumen del dashboard (`SUMMARY_REPORT`) en segundo plano, registrando el ciclo `PENDING -> RUNNING -> COMPLETED/FAILED` en un `ConcurrentHashMap`, emitiendo logs SLF4J sin exponer secretos y auditando en `audit_logs` (`IMPORT_ASYNC` / `REPORT_ASYNC`).
   - Expuesto [`AsyncJobController`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AsyncJobController.java) (`/api/jobs/import`, `/api/jobs/report` devolviendo `202 Accepted`; `/api/jobs`, `/api/jobs/{jobId}` y `/api/jobs/metrics`), protegido en [`SecurityConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java) (solo `ADMIN`/`ANALYST` pueden lanzar tareas).
2. **Recurso compartido protegido con `ReentrantLock`:**
   - Creado [`ConcurrentMetricsRegistry`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsRegistry.java) protegiendo contadores compuestos (`totalImportsExecuted`, `totalVulnerabilitiesImported`, `totalReportsGenerated`, `totalFailedJobs`, `lastUpdatedAt`) mediante `ReentrantLock` con patrón `lock()` / `try-finally unlock()`.
3. **Colección Postman reproducible (`backend/tests/`):**
   - Creados [`VulnFollowUp.postman_collection.json`](./backend/tests/VulnFollowUp.postman_collection.json) (6 carpetas con aserciones `pm.test`: login con los 3 roles, `/api/providers`, CRUD de activos, filtros/estado/CVSS de vulnerabilidades, importación JSON con rollback, `/api/jobs/**`, `/api/dashboard/summary` y rechazos `401`/`403`/`400`) y [`VulnFollowUp.local.postman_environment.json`](./backend/tests/VulnFollowUp.local.postman_environment.json) (`https://localhost:8443`).
4. **Pruebas automatizadas de concurrencia y condición de carrera:**
   - [`ConcurrencyRaceConditionTest`](./backend/src/test/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyRaceConditionTest.java) demuestra de forma reproducible cómo 8 hilos × 2.000 incrementos pierden actualizaciones sin sincronización frente a la preservación exacta de invariantes en `ConcurrentMetricsRegistry`.
   - [`AsyncJobsIntegrationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/web/AsyncJobsIntegrationTest.java) valida RBAC (`403` para `VIEWER`), ciclo completo `202 -> COMPLETED` y `FAILED` con rollback en `/api/jobs/**`, auditoría y validez de los ficheros JSON de Postman.

#### 2. Por qué se tomó esta decisión
- **`ReentrantLock` frente a `AtomicLong` aislados:** Cuando una operación actualiza varios campos relacionados a la vez (incrementar `totalImportsExecuted`, sumar `totalVulnerabilitiesImported` y sellar `lastUpdatedAt`), `AtomicLong` independientes no garantizan consistencia entre sí; `ReentrantLock` protege toda la sección crítica y asegura instantáneas (`snapshot()`) coherentes.
- **Pasar `actorId` (no la entidad JPA `User`) al hilo worker:** Evita errores de entidad *detached* entre el hilo HTTP y los hilos del `ExecutorService`.

#### 3. 🎤 Claves para defender este paso en la presentación
- *«¿Dónde demostráis un problema real de concurrencia y su solución?»* En `ConcurrencyRaceConditionTest`: lanzamos 8 hilos simultáneos con `CountDownLatch`; el contador sin sincronización pierde actualizaciones (`< 16.000`), mientras `ConcurrentMetricsRegistry` con `ReentrantLock` conserva exactamente `16.000` importaciones y `32.000` vulnerabilidades.
- *«¿Por qué `/api/jobs/import` devuelve `202 Accepted` y no `200 OK`?»* Porque la petición encola la tarea en `ExecutorService` y responde de inmediato sin bloquear al cliente web o móvil mientras consulta el progreso en `GET /api/jobs/{jobId}`.

---

### 🔹 Paso 13: Alineación de Compatibilidad Clientes–Backend (`#10` / `#12` ↔ `#31` / `#32`)

- **Fecha:** 9 de diciembre de 2026  
- **Responsable:** Dani Daroca (`danidaroca`)  
- **Issues asociadas:** `#31` (*12. Esqueleto funcional Clientes*) y `#32` (*13. Memoria PDF del Hito*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Desarrollo de Interfaces (DI), Programación Multimedia y Dispositivos Móviles (PMDM)  

#### 1. Qué se ha hecho
1. **Sincronización exacta de DTOs y errores REST (`desktop-client/` y `android-app/`):**
   - Corregido el mapeo de activos afectados en [`desktop-client/src/api.ts`](./desktop-client/src/api.ts) y añadido en [`ApiClient.kt`](./android-app/app/src/main/java/es/nebrija/vulnfollowup/mobile/ApiClient.kt) para leer `affectedAssets` (`List<String>`) de `VulnerabilitySummaryDto`, además de extraer mensajes homogéneos de `ApiErrorDto` (`message` / `error`).
   - Retirado el *fallback* temporal HTTP Basic sobre `404` al estar operativo `POST /api/auth/login` con JWT Bearer, y deshabilitado el tráfico en texto plano en Android (`android:usesCleartextTraffic="false"` en [`AndroidManifest.xml`](./android-app/app/src/main/AndroidManifest.xml)), además de sustituir `TabRow` deprecado por `PrimaryTabRow`.
   - Añadido proxy de desarrollo `/api -> https://localhost:8443` (`secure: false`) en [`vite.config.ts`](./desktop-client/vite.config.ts) para facilitar pruebas locales con certificado SSL autofirmado.
2. **Actualización documental de endpoints asíncronos (`#12`):**
   - Incorporados `/api/jobs/import`, `/api/jobs/report` y `/api/jobs/{jobId}` en la matriz de [`docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md`](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md) y [`docs/MEMORIA_HITO_BLOQUE_DANI.md`](./docs/MEMORIA_HITO_BLOQUE_DANI.md).

---

### 🔹 Paso 14: Cierre del Hito de Seguimiento (60–70 %): `README.md` EN, Memoria PDF Única, Casos de Uso/Flujos y Entrega ZIP

- **Fecha:** 9 de diciembre de 2026  
- **Responsable:** Diego Verdaguer (`dverdaguersebastian`) & Dani Daroca (`danidaroca`)  
- **Issue asociada:** `#32` (*13. Memoria PDF del Hito (60-70%), Casos de Uso + Flujos, README EN y Entrega ZIP*)  
- **Estado:** ✅ Completado y verificado  
- **Módulos implicados:** Todos los módulos del Proyecto Intermodular (Hito 11/12/2026)  

#### 1. Qué se ha hecho
1. **`README.md` técnico completo en inglés:** Documentados requisitos, inicialización de MySQL (`schema.sql` + `data.sql`), generación del certificado SSL `PKCS12` local con `keytool`, arranque del backend HTTPS, ejecución de la suite automatizada (`41` tests) y colección Postman (`28` peticiones con los 3 roles), puesta en marcha de `desktop-client/` y `android-app/`, árbol completo del repositorio y sección `UI/UX Design & Prototypes`.
2. **Borradores estructurados de Digitalización y Sostenibilidad:** Creados [`docs/digitalizacion/BORRADOR_DIGITALIZACION_DORA.md`](./docs/digitalizacion/BORRADOR_DIGITALIZACION_DORA.md) y [`docs/sostenibilidad/BORRADOR_SOSTENIBILIDAD_ODS.md`](./docs/sostenibilidad/BORRADOR_SOSTENIBILIDAD_ODS.md) (ODS 8, 9, 12, 16 y prácticas *Green Software* aplicadas).
3. **Memoria Técnica Única en PDF (`docs/VulnFollowUp - Memoria Tecnica Hito Seguimiento (60-70%).pdf`):** Documento de 11 páginas que integra ficha exacta de stack/versiones, arquitectura por capas y E/R 3FN sincronizado ([`Diagrama_ER.png`](./database/Diagrama_ER.png) con `is_current` y `assets.name UNIQUE`), seguridad SSL/JWT/RBAC y concurrencia `ExecutorService` + `ReentrantLock`, especificación formal de Casos de Uso ([`docs/api/CASOS_DE_USO_Y_FLUJOS.md`](./docs/api/CASOS_DE_USO_Y_FLUJOS.md)) + **4 diagramas de flujo con decisiones**, UI/UX WCAG 2.1 AA (M1–M5, W1–W4) + navegación y mapeo REST, proceso BPMN SGE, síntesis IPE II, borradores de Digitalización/Sostenibilidad/Inglés y declaración de uso responsable de IA.
4. **Compatibilidad H2/MySQL, prueba multi-registro de rollback y paquete `.zip`:** Corregido `/*!40101 SET NAMES utf8mb4 */;` en `schema.sql` y `data.sql` (`41/41` tests en verde incluyendo `SchemaValidationTest`), reforzada la petición de rollback en Postman con registro válido previo + inválido, y generado el archivo `.zip` limpio de entrega desde `HEAD` en `dist-entrega/` (excluido de Git).

---

*(Las siguientes entradas se añadirán en la Fase 3 — Clientes completos, `ProcessBuilder`, caché offline Android y `docker-compose.yml` — de cara a la Defensa Final de febrero de 2027).*
