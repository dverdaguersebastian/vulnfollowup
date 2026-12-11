# Especificación de Casos de Uso y Diagramas de Flujo — VulnFollowUp

**Proyecto Intermodular · 2.º DAM (Curso 2026–2027)** · **Instituto Nebrija de Formación Profesional**  
**Alcance:** Hito de Seguimiento (60–70 %) · **Bloques cubiertos:** AD, PSP, DI, PMDM y SGE

Este documento formaliza el catálogo completo de casos de uso implementados en la API REST HTTPS (`https://localhost:8443`), especificando para cada uno sus **actores**, **precondiciones**, **flujo principal**, **flujos alternativos / manejo de errores HTTP** y **postcondiciones**, junto con diagramas de flujo con puntos de decisión explícitos.

---

## Matriz Resumen de Casos de Uso y Endpoints

| Código | Caso de Uso | Actores Autorizados | Endpoints REST Principales |
| :---: | :--- | :--- | :--- |
| **CU0** | Autenticación JWT sobre HTTPS y Control RBAC | `ADMIN`, `ANALYST`, `VIEWER` | `POST /api/auth/login` |
| **CU1** | Importación Masiva JSON Transaccional (Síncrona / Asíncrona) | `ADMIN`, `ANALYST` (`403` a `VIEWER`) | `POST /api/vulnerabilities/import`, `POST /api/jobs/import`, `GET /api/jobs/{jobId}`, `GET /api/jobs/metrics` |
| **CU2** | Gestión de Activos Tecnológicos y Vinculación a Proveedores TIC | `ADMIN`, `ANALYST` (`GET` todos; escritura `403` a `VIEWER`) | `GET /api/assets`, `GET /api/assets/{id}`, `POST /api/assets`, `PUT /api/assets/{id}` |
| **CU3** | Alta Manual, Filtrado Dinámico y Valoración CVSS v3.1 / v4.0 | `ADMIN`, `ANALYST` (`GET` todos; escritura `403` a `VIEWER`) | `GET /api/vulnerabilities`, `GET /api/vulnerabilities/{id}`, `POST /api/vulnerabilities`, `POST /api/vulnerabilities/{id}/assessment` |
| **CU4** | Ciclo de Remediación, Cambio de Estado y Evidencia Obligatoria | `ADMIN`, `ANALYST` (`403` a `VIEWER`) | `PATCH /api/vulnerabilities/{id}/status` |
| **CU5** | Consulta Filtrada de Solo Lectura y Dashboard Analítico JDBC | `VIEWER`, `ANALYST`, `ADMIN` | `GET /api/vulnerabilities`, `GET /api/dashboard/summary`, `POST /api/jobs/report` |
| **CU-SGE** | Gobernanza DORA de Proveedores TIC e Informe de Riesgo | `ADMIN` (alta/edición); `ANALYST` y `VIEWER` (`GET` lectura) | `GET /api/providers`, `POST /api/providers`, `PUT /api/providers/{id}`, `GET /api/providers/{id}/report` |

---

## CU0 · Autenticación JWT sobre HTTPS y Autorización RBAC

- **Actores:** Usuario registrado (`ADMIN`, `ANALYST` o `VIEWER`) a través de Postman, SPA Web o App Android.
- **Precondiciones:**
  1. El servidor Spring Boot está operando sobre HTTPS (`PKCS12`, puerto `8443`).
  2. La base de datos MySQL contiene el usuario activo (`users.is_active = TRUE`) con `password_hash` cifrado mediante **BCrypt (coste 10)**.
  3. El cliente dispone de credenciales válidas (`username`, `password`).
- **Flujo Principal:**
  1. El cliente envía `POST /api/auth/login` con cuerpo JSON (`LoginRequestDto`: `username`, `password`) validado con `@Valid`.
  2. `AuthController` delega la autenticación en `AuthenticationManager` y `CustomUserDetailsService`.
  3. `PasswordEncoder` (`BCryptPasswordEncoder`) verifica el hash almacenado en `users.password_hash` y comprueba `is_active = TRUE`.
  4. `JwtService` genera un token **JWT HMAC-SHA256** con `sub` (username), `role` (`ADMIN`/`ANALYST`/`VIEWER`) y expiración de `3600000 ms` (1 hora).
  5. `AuditLogService` registra el evento `LOGIN` en la tabla `audit_logs` con `user_id` e IP de origen.
  6. El servidor devuelve `200 OK` con `LoginResponseDto` (`token`, `tokenType: "Bearer"`, `expiresInMs`, `username`, `role`).
  7. En peticiones posteriores, `JwtAuthenticationFilter` extrae el header `Authorization: Bearer <token>`, valida firma y caducidad, puebla `SecurityContextHolder` y `SecurityConfig` / `@PreAuthorize` evalúan la matriz RBAC en servidor.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA0.1 (Campos vacíos o JSON inválido):** `@Valid` / `GlobalExceptionHandler` devuelve **`400 Bad Request`** (`ApiErrorDto`).
  - **FA0.2 (Credenciales erróneas o usuario desactivado):** `BadCredentialsException` o `DisabledException` → **`401 Unauthorized`** con mensaje genérico `"Credenciales inválidas o cuenta desactivada"` (sin filtrar si el usuario existe).
  - **FA0.3 (Petición sin token o JWT manipulado/expirado):** `JwtAuthenticationFilter` no autentica el contexto → `AuthenticationEntryPoint` responde **`401 Unauthorized`**.
  - **FA0.4 (Rol insuficiente en servidor):** por ejemplo `VIEWER` intentando `POST`/`PUT`/`PATCH` o `ANALYST` intentando `POST`/`PUT /api/providers` → `AccessDeniedHandler` responde **`403 Forbidden`**.
- **Postcondiciones:** El cliente dispone de un JWT stateless válido; el acceso queda auditado en `audit_logs` sin registrar la contraseña en logs ni en base de datos.

```mermaid
flowchart TD
    A(["Inicio: Petición HTTPS (puerto 8443)"]) --> B{"¿Endpoint es /api/auth/login?"}
    B -- "Sí" --> C["Validar DTO LoginRequestDto (@Valid)"]
    C --> D{"¿Usuario activo y BCrypt válido?"}
    D -- "No" --> E["401 Unauthorized (ApiErrorDto)"]
    D -- "Sí" --> F["Emitir JWT HMAC-SHA256 + Registrar LOGIN en audit_logs"]
    F --> G["200 OK (LoginResponseDto)"]
    B -- "No" --> H{"¿Header Bearer JWT presente y firma/expiración válida?"}
    H -- "No" --> E
    H -- "Sí" --> I["Cargar Authentication (rol RBAC) en SecurityContext"]
    I --> J{"¿Rol autorizado para método + ruta en SecurityConfig?"}
    J -- "No" --> K["403 Forbidden (Permisos insuficientes)"]
    J -- "Sí" --> L(["Ejecutar Controller REST y devolver 200/201/202"])
```

---

## CU1 · Importación Masiva JSON Transaccional (Síncrona y Asíncrona)

- **Actores:** `ADMIN`, `ANALYST` (bloqueado para `VIEWER`).
- **Precondiciones:**
  1. Usuario autenticado con JWT válido de rol `ADMIN` o `ANALYST`.
  2. Existen los activos referenciados en `assets` (IDs presentes en `affected_assets`).
  3. El payload es un array JSON no vacío (archivo multipart `file` o cuerpo `application/json`, p. ej. `data/vulnerabilities.json` con 20 CVEs).
- **Flujo Principal (Modo Síncrono: `POST /api/vulnerabilities/import`):**
  1. `VulnerabilityController` recibe el flujo JSON y llama a `VulnerabilityImportService.importFromStream(...)` bajo `@Transactional(rollbackFor = Exception.class)`.
  2. Jackson deserializa el array a `List<VulnerabilityImportDto>`.
  3. Por cada registro del lote, el servicio valida campos obligatorios (`cve_id`, `title`, `description`, `reported_date`, `status`, `affected_assets`, `cvss`), unicidad de `cve_id` dentro del propio fichero y reglas estrictas de `CvssValidator` (versión `3.1`/`4.0`, regex oficial del vector, rango `0.0–10.0` con 1 decimal y coherencia de `severity`).
  4. Si `cve_id` ya existe en `vulnerabilities`, se omite el registro de forma idempotente y se añade un aviso en `warnings`.
  5. Se resuelven todos los `assetId` de `affected_assets` en `AssetRepository` y se persiste la entidad `Vulnerability` junto con su `CvssAssessment` (`is_current = TRUE`) y enlaces `vulnerability_assets`.
  6. Si el lote termina con **0 errores**, se confirma la transacción (`COMMIT`), se registra `IMPORT_JSON` en `audit_logs` y se devuelve `200 OK` con `ImportReport` (`totalProcessed`, `importedCount`, `skippedDuplicates`, `warnings`).
- **Flujo Principal Alternativo (Modo Asíncrono: `POST /api/jobs/import`):**
  1. `AsyncJobController` registra un trabajo `PENDING` en `ConcurrentHashMap` con un `jobId` UUID y lo envía al pool `ExecutorService` (`vulnTaskExecutor`, 4 hilos `vulnfollowup-worker-*`).
  2. El endpoint responde inmediatamente **`202 Accepted`** con `AsyncJobDto`.
  3. El worker ejecuta `VulnerabilityImportService.importFromStream(...)`, actualiza `ConcurrentMetricsRegistry` protegido con **`ReentrantLock`** (`recordSuccessfulImport` o `recordFailedJob`), audita (`IMPORT_ASYNC`) y transiciona el estado a `COMPLETED` o `FAILED`, consultable vía `GET /api/jobs/{jobId}` y `GET /api/jobs/metrics`.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA1.1 (Usuario `VIEWER`):** `SecurityConfig` rechaza con **`403 Forbidden`**.
  - **FA1.2 (Fichero vacío o JSON mal formado):** `IllegalArgumentException` o `DatasetImportException` → **`400 Bad Request`**.
  - **FA1.3 (Error en cualquier registro del lote — vector CVSS inválido, score incoherente con severidad, `cve_id` duplicado en el JSON o `assetId` inexistente):** se acumulan todos los fallos con número de fila y `cve_id`, se lanza `DatasetImportException`, Spring ejecuta **ROLLBACK completo** de toda la transacción (ningún registro previo válido del lote queda guardado en BD) y devuelve **`400 Bad Request`** (en modo síncrono) o marca el job como `FAILED` con la lista detallada de errores (en modo asíncrono).
- **Postcondiciones:** O bien todas las vulnerabilidades nuevas válidas quedan persistidas atómicamente con sus valoraciones CVSS y relaciones N:M, o la base de datos permanece intacta tras el rollback.

```mermaid
flowchart TD
    A(["Inicio: POST /api/vulnerabilities/import o /api/jobs/import"]) --> B{"¿Rol ADMIN o ANALYST?"}
    B -- "No (VIEWER)" --> C["403 Forbidden"]
    B -- "Sí" --> D{"¿Payload JSON válido y array no vacío?"}
    D -- "No" --> E["400 Bad Request (JSON mal formado/vacío)"]
    D -- "Sí" --> F["Si /jobs/import: devolver 202 Accepted y encolar en ExecutorService"]
    F --> G["Iniciar @Transactional(rollbackFor = Exception.class)"]
    G --> H["Iterar registros i = 1..N"]
    H --> I{"¿cve_id ya existe en BD?"}
    I -- "Sí" --> J["Omitir (idempotente) + añadir warning"]
    I -- "No" --> K{"¿Campos, CvssValidator (3.1/4.0) y assetIds válidos?"}
    K -- "No" --> L["Acumular error con fila y cve_id en errors[]"]
    K -- "Sí" --> M["Guardar Vulnerability + CvssAssessment + N:M"]
    J --> N{"¿Quedan registros?"}
    L --> N
    M --> N
    N -- "Sí" --> H
    N -- "No" --> O{"¿errors[] vacío?"}
    O -- "No" --> P["ROLLBACK total de la transacción + métricas failed (ReentrantLock)"]
    P --> Q["400 Bad Request (síncrono) o Job FAILED con detalle (asíncrono)"]
    O -- "Sí" --> R["COMMIT + AuditLog + actualizar ConcurrentMetricsRegistry (ReentrantLock)"]
    R --> S(["200 OK (ImportReport) o Job COMPLETED"])
```

---

## CU2 · Gestión de Activos Tecnológicos y Vinculación a Proveedores TIC

- **Actores:** `ADMIN`, `ANALYST` (lectura permitida para `VIEWER`).
- **Precondiciones:**
  1. Usuario autenticado con JWT válido.
  2. Si se asocia `providerId`, dicho proveedor debe existir en `tic_providers`.
- **Flujo Principal:**
  1. Para consultar: `GET /api/assets` acepta filtros opcionales (`environment`, `status`, `providerId`) y `GET /api/assets/{id}` devuelve el detalle `AssetResponseDto`.
  2. Para alta (`POST /api/assets`) o actualización (`PUT /api/assets/{id}`), `AssetController` valida el cuerpo `AssetRequestDto` (`@Valid`: `name`, `type`, `environment`, `manager`, `status`, `providerId`, `description`).
  3. `AssetService` comprueba unicidad de `name` (normalizado con `.trim()`), verifica que `providerId` exista en `TicProviderRepository` (si no es nulo), persiste el registro en `assets` y guarda el evento `CREATE` / `UPDATE` en `audit_logs`.
  4. El servidor responde **`201 Created`** (alta) o **`200 OK`** (actualización) con `AssetResponseDto`.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA2.1 (Rol `VIEWER` en `POST`/`PUT`):** **`403 Forbidden`**.
  - **FA2.2 (Campos obligatorios inválidos o enum incorrecto):** **`400 Bad Request`**.
  - **FA2.3 (Nombre de activo duplicado):** `IllegalArgumentException` → **`400 Bad Request`**.
  - **FA2.4 (`id` de activo o `providerId` inexistente):** `NoSuchElementException` → **`404 Not Found`**.
- **Postcondiciones:** El activo queda registrado/actualizado en `assets` y vinculado al proveedor TIC correspondiente (o como activo interno si `provider_id` es `NULL`), con traza en `audit_logs`.

---

## CU3 · Alta Manual, Filtrado Dinámico y Valoración CVSS (v3.1 / v4.0)

- **Actores:** `ADMIN`, `ANALYST` (consulta permitida a `VIEWER`).
- **Precondiciones:**
  1. Usuario autenticado con JWT válido.
  2. Al menos un activo existente en `assets` para asociar en el alta (`assetIds` no vacío).
- **Flujo Principal:**
  1. **Alta de vulnerabilidad (`POST /api/vulnerabilities`):** `VulnerabilityServiceImpl.createFromRequest(...)` verifica que `cveId` no exista, valida el bloque `cvss` mediante `CvssValidator`, resuelve `assignedToUserId` (si se indica) y todos los `assetIds` en `AssetRepository`, crea la entidad en estado inicial `ABIERTA` (o el indicado), añade la primera valoración `CvssAssessment` con `is_current = TRUE`, registra `CREATE` en `audit_logs` y responde **`201 Created`** (`VulnerabilityDetailDto`).
  2. **Nueva valoración CVSS (`POST /api/vulnerabilities/{id}/assessment`):** `VulnerabilityServiceImpl.addAssessment(...)` valida el nuevo vector/score/severidad con `CvssValidator`, busca la vulnerabilidad, marca todas las valoraciones previas como `is_current = FALSE` (rotación histórica), inserta la nueva valoración como `is_current = TRUE` asociada al usuario autenticado, registra `ADD_ASSESSMENT` en `audit_logs` y devuelve **`201 Created`**.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA3.1 (Rol `VIEWER` en alta o nueva valoración):** **`403 Forbidden`**.
  - **FA3.2 (`cveId` duplicado o error de sintaxis/rango/coherencia CVSS):** `CvssValidator` detecta prefijo incorrecto (`CVSS:3.1/` vs `CVSS:4.0/`), métricas mal formadas, `base_score` fuera de `[0.0, 10.0]`, más de 1 decimal o incoherencia con `severity` → **`400 Bad Request`**.
  - **FA3.3 (Vulnerabilidad, usuario asignado o activo no encontrado):** `NoSuchElementException` → **`404 Not Found`**.
- **Postcondiciones:** La vulnerabilidad y su valoración CVSS vigente (`is_current = TRUE`) quedan persistidas de forma atómica y auditadas.

```mermaid
flowchart TD
    A(["Inicio: POST /api/vulnerabilities o /{id}/assessment"]) --> B{"¿Rol ADMIN o ANALYST?"}
    B -- "No" --> C["403 Forbidden"]
    B -- "Sí" --> D["Validar @Valid DTO y reglas CvssValidator"]
    D --> E{"¿Versión 3.1/4.0, regex vector, score [0.0-10.0] y severidad coherentes?"}
    E -- "No" --> F["400 Bad Request (detalle de incoherencia CVSS)"]
    E -- "Sí" --> G{"¿Vulnerabilidad / Activos / Usuario existen y cveId es único?"}
    G -- "No (duplicado)" --> F
    G -- "No (id inexistente)" --> H["404 Not Found"]
    G -- "Sí" --> I["En re-evaluación: marcar previas is_current = FALSE"]
    I --> J["Guardar CvssAssessment (is_current = TRUE) + relaciones N:M + AuditLog"]
    J --> K(["201 Created (VulnerabilityDetailDto)"])
```

---

## CU4 · Ciclo de Remediación, Cambio de Estado y Evidencia Obligatoria

- **Actores:** `ADMIN`, `ANALYST` (`403` para `VIEWER`).
- **Precondiciones:**
  1. Usuario autenticado con rol `ADMIN` o `ANALYST`.
  2. La vulnerabilidad existe en la tabla `vulnerabilities`.
- **Flujo Principal:**
  1. El cliente envía `PATCH /api/vulnerabilities/{id}/status` con `UpdateStatusRequestDto` (`newStatus`, `comment`).
  2. El backend extrae el usuario autor desde el contexto JWT (`Authentication`), nunca desde el cuerpo JSON, impidiendo suplantación de autoría.
  3. `VulnerabilityServiceImpl.updateStatusAndAudit(...)` verifica que `comment` no sea nulo ni vacío (`!isBlank()`).
  4. Actualiza `vulnerabilities.status` al nuevo estado (`ABIERTA`, `PENDIENTE_REMEDIACION`, `RESUELTA` o `CERRADA`), crea un registro en `remediation_comments` con `previous_status`, `new_status`, `comment_text` y `user_id`, y registra `UPDATE_STATUS` en `audit_logs`.
  5. Devuelve **`200 OK`** con el detalle actualizado (`VulnerabilityDetailDto`) incluyendo el historial completo de comentarios.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA4.1 (Rol `VIEWER`):** **`403 Forbidden`**.
  - **FA4.2 (Comentario de evidencia vacío/nulo o estado inválido):** `@NotBlank` / `IllegalArgumentException` → **`400 Bad Request`** (no se modifica el estado).
  - **FA4.3 (ID de vulnerabilidad inexistente):** `NoSuchElementException` → **`404 Not Found`**.
- **Postcondiciones:** El estado de remediación queda actualizado junto con la evidencia textual trazable y su registro inmutable en `audit_logs`.

```mermaid
flowchart TD
    A(["Inicio: PATCH /api/vulnerabilities/{id}/status"]) --> B{"¿Rol ADMIN o ANALYST?"}
    B -- "No" --> C["403 Forbidden"]
    B -- "Sí" --> D{"¿newStatus válido y comment no vacío?"}
    D -- "No" --> E["400 Bad Request (evidencia obligatoria)"]
    D -- "Sí" --> F{"¿Existe vulnerabilidad con {id}?"}
    F -- "No" --> G["404 Not Found"]
    F -- "Sí" --> H["Extraer actor desde JWT + guardar previousStatus -> newStatus"]
    H --> I["Insertar en remediation_comments + UPDATE_STATUS en audit_logs"]
    I --> J(["200 OK (VulnerabilityDetailDto)"])
```

---

## CU5 · Consulta Filtrada de Solo Lectura y Dashboard Analítico JDBC

- **Actores:** `VIEWER` (perfil principal de solo lectura), `ANALYST`, `ADMIN`.
- **Precondiciones:** Usuario autenticado con JWT válido de cualquiera de los tres roles.
- **Flujo Principal:**
  1. **Búsqueda filtrada (`GET /api/vulnerabilities`):** el cliente envía parámetros opcionales (`severity`, `status`, `assetId`, `assignedToUserId`, `minScore`, `maxScore`) y paginación (`page`, `size=20`, `sort`). `VulnerabilitySpecification` construye una consulta dinámica parametrizada con **JPA Criteria API** (inmune a inyección SQL) y devuelve `Page<VulnerabilitySummaryDto>` con **`200 OK`**.
  2. **Detalle (`GET /api/vulnerabilities/{id}`):** devuelve la ficha completa incluyendo activos afectados, historial CVSS y comentarios de remediación.
  3. **Dashboard analítico (`GET /api/dashboard/summary`):** `DashboardJdbcDao` ejecuta consultas SQL agregadas directas mediante **`JdbcTemplate`** (`COUNT`, `AVG(base_score)`, agrupación por `status` y `severity` vigente `is_current = TRUE`) sin hidratar grafos JPA en memoria, devolviendo `DashboardSummaryDto` (`200 OK`).
  4. *(Opcional para `ADMIN`/`ANALYST`)* **Informe resumen asíncrono (`POST /api/jobs/report`):** ejecuta `DashboardJdbcDao.getSummary()` en un hilo worker del `ExecutorService`, incrementa `totalReportsGenerated` bajo `ReentrantLock` y devuelve **`202 Accepted`**.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA5.1 (Sin token o token inválido):** **`401 Unauthorized`**.
  - **FA5.2 (Parámetros de filtro con tipo/enum inválido):** `MethodArgumentTypeMismatchException` → **`400 Bad Request`**.
  - **FA5.3 (Detalle de ID inexistente):** **`404 Not Found`**.
  - **FA5.4 (Usuario `VIEWER` intentando cualquier mutación o lanzar `POST /api/jobs/report`):** **`403 Forbidden`**.
- **Postcondiciones:** El cliente visualiza la información filtrada o agregada sin modificar el estado del sistema.

---

## CU-SGE · Gobernanza DORA de Proveedores TIC e Informe de Riesgo

- **Actores:** `ADMIN` (alta y edición contractual); `ANALYST` y `VIEWER` (consulta e informe).
- **Precondiciones:** Usuario autenticado; en alta/edición, el rol debe ser `ADMIN`.
- **Flujo Principal:**
  1. **Alta (`POST /api/providers`) / Edición (`PUT /api/providers/{id}`):** exclusivo de **`ADMIN`**. `TicProviderServiceImpl` valida unicidad del nombre del proveedor y almacena criticidad DORA (`BAJA`, `MEDIA`, `ALTA`, `CRITICA`), referencia de contrato y fecha de revisión (`contractReviewDate`). Responde **`201 Created`** / **`200 OK`**.
  2. **Evaluación automática `"EN_RIESGO"` (`GET /api/providers` y `GET /api/providers/{id}/report`):** accesible para todos los roles autenticados. El servicio consulta los activos vinculados (`provider_id`) y sus vulnerabilidades abiertas (`ABIERTA` / `PENDIENTE_REMEDIACION`), clasificando automáticamente el estado DORA como **`"EN_RIESGO"`** si:
     - `contractReviewDate < LocalDate.now()` (revisión contractual vencida), **o**
     - `criticality == CRITICA` y existe alguna vulnerabilidad pendiente cuya valoración CVSS vigente tiene `severity == CRITICA`.
     En caso contrario, devuelve **`"CONFORME"`**.
- **Flujos Alternativos y Manejo de Errores:**
  - **FA-SGE.1 (`ANALYST` o `VIEWER` intentando `POST`/`PUT /api/providers`):** **`403 Forbidden`** (verificado tanto en `SecurityConfig` como en `@PreAuthorize("hasRole('ADMIN')")`).
  - **FA-SGE.2 (Nombre duplicado o fecha/criticidad inválida):** **`400 Bad Request`**.
  - **FA-SGE.3 (`id` de proveedor inexistente):** **`404 Not Found`**.
- **Postcondiciones:** El proveedor TIC queda registrado/actualizado y su exposición DORA (`EN_RIESGO` / `CONFORME`) y activos dependientes quedan disponibles para auditoría y remediación.

```mermaid
flowchart TD
    A(["Inicio: Operación sobre /api/providers"]) --> B{"¿Método es POST o PUT?"}
    B -- "Sí" --> C{"¿Rol es ADMIN?"}
    C -- "No (ANALYST / VIEWER)" --> D["403 Forbidden (Solo ADMIN)"]
    C -- "Sí" --> E{"¿Datos válidos y nombre único?"}
    E -- "No" --> F["400 Bad Request"]
    E -- "Sí" --> G["Guardar / Actualizar tic_providers"]
    B -- "No (GET lista o /{id}/report)" --> H{"¿Proveedor existe?"}
    H -- "No" --> I["404 Not Found"]
    G --> J["Evaluar regla DORA sobre activos y CVEs abiertas"]
    H -- "Sí" --> J
    J --> K{"¿contractReviewDate < hoy O (CRITICA con CVE CRITICA abierta)?"}
    K -- "Sí" --> L["doraStatus = EN_RIESGO + motivos + pendientes"]
    K -- "No" --> M["doraStatus = CONFORME"]
    L --> N(["200 OK / 201 Created (ProviderResponseDto / ProviderReportDto)"])
    M --> N
```
