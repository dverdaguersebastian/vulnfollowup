# 📖 Guía Masticada y Explicación Archivo por Archivo - VulnFollowUp (Backend)

> **Proyecto Intermodular · 2.º DAM (Curso 2026-2027)**  
> **Centro:** Instituto Nebrija de Formación Profesional  
> **Objetivo de este documento:** Explicar en un lenguaje sencillo, claro y sin tecnicismos innecesarios qué hace exactamente cada uno de los archivos creados en el backend, por qué existen y cómo se comunican entre sí. Ideal para repasar, estudiar y defender el proyecto.

---

## 💡 1. La analogía del Restaurante (¿Cómo funciona todo junto?)

Para no perderte entre tantas carpetas y nombres técnicos, imagina que nuestro backend es un **restaurante de alta cocina**:

1. **La Base de Datos (MySQL):** Es la despensa y el almacén donde se guardan físicamente todos los datos.
2. **Las Entidades (`model/entity`):** Son los ingredientes clasificados (carne, verdura, salsa). En código, representan las filas de las tablas.
3. **Los Enums (`model/enums`):** Son las etiquetas fijas (ej. "fresco", "congelado", "caducado"). Evitan que alguien invente una etiqueta no permitida.
4. **Los Repositorios (`repository`):** Son los mozos de almacén. Son los únicos que tienen las llaves de la despensa. Si la cocina necesita algo, se lo pide a ellos con frases como *"dame las vulnerabilidades abiertas"* o *"cuenta cuántas hay por estado"*.
5. **El Filtro y la Especificación (`specification`):** Es la hoja de pedido personalizada. Si un cliente pide *"platos picantes, sin gluten y que cuesten menos de 10 €"*, este componente se asegura de traducir esa petición a un lenguaje exacto y seguro para que el mozo de almacén no traiga nada que no corresponda ni sufra robos (*inyección SQL*).
6. **El Servicio (`service`):** Es el Chef principal. Recibe la comanda, comprueba que se cumplan las reglas (ej. no se puede cerrar una vulnerabilidad sin dejar un comentario justificativo) y le pide a los mozos de almacén los datos necesarios para cocinar la respuesta.

---

## 🗺️ 2. Mapa Visual de los Archivos Creados

```text
backend/
├── mvnw / mvnw.cmd                                       # 0. Maven Wrapper para ejecutar sin instalar Maven
├── pom.xml                                               # 1. Lista de la compra del proyecto (dependencias)
└── src/
    ├── main/
    │   ├── resources/
    │   │   └── application.properties                    # 2. Configuración externalizada y conexión a MySQL
    │   └── java/es/nebrija/vulnfollowup/
    │       ├── VulnFollowUpApplication.java              # 3. El botón de encendido del backend
    │       │
    │       ├── model/enums/                              # 4. Las etiquetas y valores cerrados
    │       │   ├── Role.java                             # Permisos: ADMIN, ANALYST, VIEWER
    │       │   ├── Criticality.java                      # Criticidad proveedor DORA: BAJA, MEDIA, ALTA, CRITICA
    │       │   ├── Environment.java                      # Dónde corre el activo: PRODUCCION, PREPRODUCCION, etc.
    │       │   ├── AssetStatus.java                      # Estado activo: ACTIVO, INACTIVO, MANTENIMIENTO
    │       │   ├── VulnerabilityStatus.java              # Fases del fallo: ABIERTA, PENDIENTE, RESUELTA, CERRADA
    │       │   ├── CvssVersion.java                      # Versiones estándar: 3.1 o 4.0
    │       │   └── Severity.java                         # Gravedad CVSS: NINGUNA, BAJA, MEDIA, ALTA, CRITICA
    │       │
    │       ├── model/converter/                          # 4b. Conversores automáticos JPA
    │       │   └── CvssVersionConverter.java             # Traduce CvssVersion (V3_1/V4_0) <-> '3.1'/'4.0' en BD
    │       │
    │       ├── model/entity/                             # 5. Los moldes de las tablas de la BD
    │       │   ├── User.java                             # Tabla 'users'
    │       │   ├── TicProvider.java                      # Tabla 'tic_providers'
    │       │   ├── Asset.java                            # Tabla 'assets' (name único)
    │       │   ├── Vulnerability.java                    # Tabla 'vulnerabilities' (El rey del sistema)
    │       │   ├── CvssAssessment.java                   # Tabla 'cvss_assessments' (con isCurrent y CvssVersion)
    │       │   ├── RemediationComment.java               # Tabla 'remediation_comments' (estados con Enum)
    │       │   └── AuditLog.java                         # Tabla 'audit_logs'
    │       │
    │       ├── repository/                               # 6. Quienes hablan con la base de datos
    │       │   ├── UserRepository.java
    │       │   ├── TicProviderRepository.java
    │       │   ├── AssetRepository.java
    │       │   ├── CvssAssessmentRepository.java
    │       │   ├── RemediationCommentRepository.java
    │       │   ├── AuditLogRepository.java
    │       │   ├── VulnerabilityRepository.java          # Repositorio principal (Specification + agregaciones)
    │       │   ├── specification/
    │       │   │   ├── VulnerabilityFilter.java          # La caja donde metes los filtros opcionales
    │       │   │   └── VulnerabilitySpecification.java   # El traductor de filtros a consultas SQL seguras
    │       │   └── jdbc/
    │       │       └── DashboardJdbcDao.java             # DAO JDBC puro (JdbcTemplate) para métricas
    │       │
    │       ├── security/                                 # 6b. Seguridad HTTPS / JWT / RBAC (PSP)
    │       │   ├── CustomUserDetailsService.java         # Adapta User de BD a Spring Security
    │       │   ├── JwtService.java                       # Firma y valida tokens JWT HMAC-SHA256
    │       │   ├── JwtAuthenticationFilter.java          # Lee Authorization: Bearer y autentica la petición
    │       │   └── SecurityConfig.java                   # Cadena de filtros, CORS y matriz RBAC
    │       │
    │       ├── concurrency/                              # 6c. Concurrencia PSP (ExecutorService + ReentrantLock)
    │       │   ├── ConcurrencyConfig.java                # Pool fijo ExecutorService (vulnfollowup-worker-N)
    │       │   ├── ConcurrentMetricsRegistry.java        # Recurso compartido protegido por ReentrantLock
    │       │   ├── ConcurrentMetricsDto.java             # Instantánea de métricas sincronizadas
    │       │   ├── AsyncTaskService.java                 # Ejecución en segundo plano y seguimiento por jobId
    │       │   ├── AsyncJobStatus.java                   # Estados: PENDING, RUNNING, COMPLETED, FAILED
    │       │   └── AsyncJobDto.java                      # DTO de estado de tarea asíncrona
    │       │
    │       ├── service/                                  # 7. La lógica y reglas de negocio
    │       │   ├── AuditLogService.java                  # Registro centralizado de trazabilidad (audit_logs)
    │       │   ├── AssetService.java                     # Lógica CRUD y DTOs de activos tecnológicos
    │       │   ├── VulnerabilityService.java             # Contrato de lo que el sistema sabe hacer
    │       │   ├── impl/VulnerabilityServiceImpl.java    # El que ejecuta las reglas y coordina todo
    │       │   ├── validation/CvssValidator.java         # Validador estricto CVSS v3.1 / v4.0
    │       │   └── importer/                             # Importador JSON transaccional (CU1 / #9)
    │       │       ├── VulnerabilityImportService.java   # Carga atómica @Transactional con rollback completo
    │       │       ├── DatasetImportException.java       # Excepción unchecked con lista de errores detallada
    │       │       └── dto/
    │       │           ├── VulnerabilityImportDto.java   # Molde JSON de vulnerabilidad
    │       │           ├── CvssImportDto.java            # Molde JSON del bloque cvss
    │       │           └── ImportReport.java             # Resumen de importación (importados/omitidos)
    │       │
    │       └── web/                                      # 8. Capa REST (Controladores, DTOs y Errores)
    │           ├── advice/GlobalExceptionHandler.java    # Traduce excepciones a JSON 400/401/403/404/409
    │           ├── controller/
    │           │   ├── AuthController.java               # POST /api/auth/login
    │           │   ├── AssetController.java              # GET/POST/PUT /api/assets
    │           │   ├── TicProviderController.java        # GET/POST/PUT /api/providers y reporte DORA
    │           │   ├── VulnerabilityController.java      # CRUD, filtros, estado, assessment e import
    │           │   ├── AsyncJobController.java           # POST/GET /api/jobs y /api/jobs/metrics
    │           │   └── DashboardController.java          # GET /api/dashboard/summary
    │           └── dto/                                  # Records @Valid de entrada y salida HTTP
    │
    ├── tests/                                            # 8b. Colección y entorno Postman (HTTPS 8443)
    │   ├── VulnFollowUp.postman_collection.json          # Suite de pruebas automatizadas (6 bloques)
    │   └── VulnFollowUp.local.postman_environment.json   # Variables locales y credenciales demo
    │
    └── test/                                             # 9. Las pruebas para demostrar que no falla
        ├── resources/application-test.properties         # Configuración de base de datos volátil H2 (sin SSL)
        └── java/es/nebrija/vulnfollowup/
            ├── concurrency/ConcurrencyRaceConditionTest.java # Demo lost updates vs ReentrantLock
            ├── controller/TicProviderControllerTest.java # Pruebas MockMvc de proveedores TIC y DORA
            ├── data/InitialDatasetsIntegrityTest.java    # Valida los 4 JSON de ../data/, BCrypt y CVSS
            ├── database/SchemaValidationTest.java        # Valida schema.sql frente a JPA con ddl-auto=validate
            ├── repository/VulnerabilityRepositoryTest.java # Batería de 10 pruebas Criteria/JPQL en H2
            ├── repository/jdbc/DashboardJdbcDaoTest.java # Pruebas SQL nativas del DAO JDBC
            ├── service/TicProviderServiceTest.java       # Pruebas unitarias de regla DORA EN_RIESGO
            ├── service/VulnerabilityServiceTest.java     # Pruebas unitarias Mockito de VulnerabilityServiceImpl
            ├── service/importer/VulnerabilityImportServiceTest.java # Pruebas de importación real + rollback
            ├── web/ApiSecurityAndEndpointsIntegrationTest.java # Suite MockMvc de JWT, RBAC y endpoints REST
            └── web/AsyncJobsIntegrationTest.java         # Pruebas de ExecutorService, rollback asíncrono y Postman JSON
```

---

## 📂 3. Explicación Masticada de Todos y Cada Uno de los Archivos

### 📦 3.1. Archivos de Configuración, Wrapper y Arranque

#### 📄 [`mvnw.cmd`](./backend/mvnw.cmd) y [`mvnw`](./backend/mvnw)
- **¿Qué son?:** El **Maven Wrapper** oficial del proyecto.
- **¿Para qué sirven?:** Permiten que cualquier miembro del equipo o el tribunal ejecute `.\mvnw.cmd test` (Windows) o `./mvnw test` (Linux/macOS) sin tener Maven previamente instalado en su ordenador. Garantiza la reproducibilidad inmediata que evalúa el Bloque B.

#### 📄 [`pom.xml`](./backend/pom.xml)
- **¿Qué es?:** El archivo de configuración de Maven (la herramienta que construye y compila el proyecto Java).
- **¿Para qué sirve?:** Contiene la lista de librerías externas necesarias para el backend: Spring Boot `3.3.4` (motor general), Spring Data JPA y Hibernate (ORM), Bean Validation, Jackson JSON (`spring-boot-starter-json`), `spring-security-crypto` (`BCryptPasswordEncoder`), el conector oficial de MySQL y la base de datos en memoria H2 para pruebas.
- **En lenguaje sencillo:** Es la *lista de la compra*. Le dice a Java qué librerías descargar para compilar y probar el código.

#### 📄 [`.env.example`](./.env.example) y [`database/data.sql`](./database/data.sql)
- **`.env.example`:** Plantilla sin secretos reales que documenta qué variables de entorno necesita el backend (`SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, rutas a los JSON) y las contraseñas de demostración (`Admin1234!`, `Analyst1234!`, `Viewer1234!`).
- **`database/data.sql`:** Script DML idempotente (`INSERT IGNORE`) alineado con `schema.sql` que precarga los 3 usuarios con hashes BCrypt reales, 3 proveedores TIC y 5 activos.

#### 📄 [`backend/src/main/resources/application.properties`](./backend/src/main/resources/application.properties)
- **¿Qué es?:** El cuaderno de ajustes del servidor.
- **¿Para qué sirve?:** Configura el puerto HTTP (`8080`), la conexión externalizada a MySQL mediante variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, evitando guardar contraseñas reales en el repositorio), las rutas a los JSON iniciales (`../data/*.json`), el pool HikariCP y la autodetección de dialecto de Hibernate 6 (sin forzar `MySQLDialect` para no romper H2 en pruebas).

#### 📄 [`VulnFollowUpApplication.java`](./backend/src/main/java/es/nebrija/vulnfollowup/VulnFollowUpApplication.java)
- **¿Qué es?:** La clase Java que contiene el método `public static void main(String[] args)`.
- **¿Para qué sirve?:** Es el interruptor general. Cuando ejecutas esta clase, Spring Boot se despierta, lee `application.properties`, se conecta a MySQL, escanea todas las entidades y repositorios y deja el backend listo.

---

### 🏷️ 3.2. Enums (`model/enums/`): El vocabulario cerrado del sistema

Los *Enums* impiden introducir valores erróneos o faltas de ortografía en columnas clave y coinciden exactamente con las restricciones `CHECK` del archivo [schema.sql](./database/schema.sql).

#### 📄 [`Role.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Role.java)
- **Valores:** `ADMIN`, `ANALYST`, `VIEWER`.
- **Qué hace:** Define los tres tipos de usuario del sistema para el control de acceso (RBAC).

#### 📄 [`Criticality.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Criticality.java)
- **Valores:** `BAJA`, `MEDIA`, `ALTA`, `CRITICA`.
- **Qué hace:** Mide la importancia de un proveedor informático externo (proveedor TIC) según el marco europeo de resiliencia financiera (DORA).

#### 📄 [`Environment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Environment.java)
- **Valores:** `PRODUCCION`, `PREPRODUCCION`, `DESARROLLO`.
- **Qué hace:** Indica en qué entorno real funciona un activo.

#### 📄 [`AssetStatus.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/AssetStatus.java)
- **Valores:** `ACTIVO`, `INACTIVO`, `MANTENIMIENTO`.
- **Qué hace:** Refleja la salud operativa de un servidor, aplicación o base de datos.

#### 📄 [`VulnerabilityStatus.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/VulnerabilityStatus.java)
- **Valores:** `ABIERTA`, `PENDIENTE_REMEDIACION`, `RESUELTA`, `CERRADA`.
- **Qué hace:** Es el semáforo del ciclo de vida de la vulnerabilidad desde que entra hasta que se verifica su cierre.

#### 📄 [`CvssVersion.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/CvssVersion.java)
- **Valores:** `V3_1 ("3.1")`, `V4_0 ("4.0")`.
- **Qué hace:** Guarda la versión del estándar CVSS Base utilizado para valorar la amenaza.

#### 📄 [`Severity.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Severity.java)
- **Valores:** `NINGUNA`, `BAJA`, `MEDIA`, `ALTA`, `CRITICA`.
- **Qué hace:** Gravedad cualitativa estándar asociada a la puntuación numérica Base (0,0 a 10,0).

#### 📄 [`CvssVersionConverter.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/converter/CvssVersionConverter.java)
- **¿Qué hace?:** Es un traductor automático (`@Converter(autoApply = true)`) entre Java (`CvssVersion.V3_1` / `V4_0`) y la columna SQL (`"3.1"` / `"4.0"`), evitando que Hibernate guarde `"V3_1"` y choque con el `CHECK` de MySQL.

---

### 🏛️ 3.3. Entidades JPA (`model/entity/`): Los moldes de los datos

Cada una de estas clases representa una **tabla** en la base de datos relacional. Cada objeto que creamos de esta clase es una **fila** real.

#### 📄 [`User.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/User.java) (Tabla `users`)
- **Qué guarda:** Los usuarios que inician sesión (nombre, contraseña hasheada en BCrypt, email corporativo, su rol y si está activo).
- **Detalle de seguridad:** Su método `toString()` omite a propósito `passwordHash` para que nunca se filtre en los archivos de log del servidor.

#### 📄 [`TicProvider.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/TicProvider.java) (Tabla `tic_providers`)
- **Qué guarda:** Empresas externas que dan servicio tecnológico (como HostingSur S.L. o CloudShield Iberia S.L.). Guarda el contrato, su criticidad según DORA y la fecha de revisión contractual (`contractReviewDate`).
- **Relación:** Tiene una lista de activos (`assets`), relación 1:N integrada directamente en el modelo relacional.

#### 📄 [`Asset.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/Asset.java) (Tabla `assets`)
- **Qué guarda:** Los activos tecnológicos de la empresa (ej. "API de pagos", "Base de datos Clientes"), garantizando nombre único (`unique = true`).
- **Relaciones:**
  - N:1 con `TicProvider`: sabe qué empresa externa lo gestiona (si es interno, este campo es nulo).
  - N:M con `Vulnerability`: un activo puede sufrir múltiples vulnerabilidades a la vez.

#### 📄 [`Vulnerability.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/Vulnerability.java) (Tabla `vulnerabilities`)
- **Qué guarda:** **Es el corazón del proyecto**. Guarda el identificador (`cveId`), título, descripción técnica, fecha de reporte, fecha objetivo, analista responsable (`assignedTo`) y estado actual.
- **Relaciones:**
  1. **N:M con `Asset` (`@ManyToMany`):** A través de la tabla intermedia `vulnerability_assets` con métodos helper `addAsset()` y `removeAsset()`.
  2. **1:N con `CvssAssessment` (`@OneToMany`):** Guarda las evaluaciones CVSS con cascada total (`CascadeType.ALL`, `orphanRemoval = true`).
  3. **1:N con `RemediationComment` (`@OneToMany`):** Guarda el historial de comentarios y evidencias de remediación.
- **Identidad:** Dos vulnerabilidades se consideran iguales si tienen el mismo `cveId`.

#### 📄 [`CvssAssessment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/CvssAssessment.java) (Tabla `cvss_assessments`)
- **Qué guarda:** La valoración CVSS Base de una vulnerabilidad: versión tipada (`CvssVersion`), vector completo (ej. `CVSS:3.1/AV:N/AC:L/...`), puntuación (`0.0` a `10.0`), severidad (`CRITICA`, `ALTA`, etc.) e indicador `isCurrent` para distinguir la evaluación vigente.

#### 📄 [`RemediationComment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/RemediationComment.java) (Tabla `remediation_comments`)
- **Qué guarda:** El libro de firmas de los analistas. Cada vez que cambia el estado de una vulnerabilidad (CU4), registra quién actuó (`user`), la evidencia aportada (`commentText`) y los estados `previousStatus` / `newStatus` tipados con el enum `VulnerabilityStatus`.

#### 📄 [`AuditLog.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/AuditLog.java) (Tabla `audit_logs`)
- **Qué guarda:** Registro de auditoría de eventos relevantes del sistema (usuario, acción, entidad afectada, IP y marca temporal).

---

### 🗄️ 3.4. Repositorios (`repository/`): La pasarela con la Base de Datos

En Spring Data JPA declaramos interfaces Java que extienden de `JpaRepository` y Spring genera las consultas SQL automáticamente por debajo.

- 📄 [`UserRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/UserRepository.java): Busca usuarios por `username`, `email` o `role`.
- 📄 [`TicProviderRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/TicProviderRepository.java): Busca proveedores por nombre, criticidad o fecha de revisión vencida (`findByContractReviewDateBeforeAndIsActiveTrue`).
- 📄 [`AssetRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/AssetRepository.java): Filtra activos por entorno, estado, tipo o proveedor TIC asociado (`findByProviderId`).
- 📄 [`CvssAssessmentRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/CvssAssessmentRepository.java): Busca valoraciones CVSS por vulnerabilidad, severidad, versión o rango de puntuación.
- 📄 [`RemediationCommentRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/RemediationCommentRepository.java): Devuelve el historial de evidencias de una vulnerabilidad ordenado del más reciente al más antiguo.
- 📄 [`AuditLogRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/AuditLogRepository.java): Consulta trazas de auditoría por entidad, usuario o rango de fechas.

#### 📄 [`VulnerabilityRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/VulnerabilityRepository.java) (El principal)
- **Consultas dinámicas:** Extiende `JpaSpecificationExecutor<Vulnerability>` y ofrece `findByFilter(VulnerabilityFilter)` (tanto en lista como paginado con `Pageable`).
- **Agregaciones del Dashboard:** Incluye `countGroupedByStatus()` y `countGroupedBySeverity()` mediante JPQL `GROUP BY` para alimentar las métricas de resumen sin traer todas las filas a memoria.

---

### 🔍 3.5. Filtrado Dinámico Inteligente (`repository/specification/`)

Permite combinar cualquiera de los 5 filtros obligatorios del enunciado (dejando vacíos los que el usuario no marque) sin concatenar cadenas SQL ni exponerse a SQL Injection.

#### 📄 [`VulnerabilityFilter.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/specification/VulnerabilityFilter.java)
- **¿Qué es?:** Un `record` Java inmutable con patrón `Builder`.
- **Qué transporta:** `severity`, `status`, `assetId`, `assignedToUserId` (responsable asignado), `minScore` y `maxScore`.
- **Validación *fail-fast*:** Si alguien pasa una puntuación menor que `0.0`, mayor que `10.0` o `minScore > maxScore`, lanza `IllegalArgumentException` antes de consultar la base de datos.

#### 📄 [`VulnerabilitySpecification.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/specification/VulnerabilitySpecification.java)
- **¿Cómo funciona con JPA Criteria API?:**
  1. Activa `query.distinct(true)` para que los `JOIN` con activos (N:M) o valoraciones CVSS (1:N) no devuelvan filas repetidas.
  2. Añade predicados opcionales para `status` y `assignedTo.id` directamente sobre `root`.
  3. Solo hace `JOIN` con `assets` si `assetId != null`, y con `cvssAssessments` si se filtra por `severity`, `minScore` o `maxScore`.
  4. Parametriza todos los valores con `CriteriaBuilder`, neutralizando cualquier intento de inyección SQL.

---

### ⚙️ 3.6. Capa de Servicio (`service/`): Las Reglas de Negocio

#### 📄 [`VulnerabilityService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/VulnerabilityService.java)
- Define el contrato de negocio para la futura API REST: búsqueda filtrada/paginada, consulta por ID/CVE, alta transaccional, cambio de estado con evidencia y conteos agregados (`countByStatus()`, `countBySeverity()`).

#### 📄 [`VulnerabilityServiceImpl.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/impl/VulnerabilityServiceImpl.java)
- Usa `@Transactional(readOnly = true)` a nivel de clase y `@Transactional` en escrituras (`create`, `updateStatus`).
- Al cambiar de estado (`updateStatus`), guarda el `RemediationComment` con `previousStatus` y `newStatus` dentro de la misma transacción atómica.
- En `countByStatus()` y `countBySeverity()`, devuelve un `EnumMap` inicializado con `0L` en todas las categorías para que el dashboard siempre reciba un mapa completo.

#### 📄 [`CvssValidator.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/validation/CvssValidator.java)
- Comprueba que toda evaluación CVSS tenga versión válida (`3.1` o `4.0`), vector Base conforme a la sintaxis oficial de FIRST.org y con prefijo coherente (`CVSS:3.1/` o `CVSS:4.0/`), puntuación `0.0–10.0` (1 decimal) y severidad cualitativa exacta.

#### 📄 [`VulnerabilityImportService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportService.java) (+ DTOs y `DatasetImportException`)
- **¿Qué hace?:** Lee ficheros JSON de vulnerabilidades (`VulnerabilityImportDto` / `CvssImportDto`), valida todas las filas con `CvssValidator`, omite CVEs ya existentes en BD (`ImportReport`) y persiste las nuevas con sus activos y valoraciones CVSS.
- **Seguridad transaccional:** Se ejecuta bajo `@Transactional(rollbackFor = Exception.class)`. Si un solo registro del fichero falla, lanza `DatasetImportException` (`RuntimeException`) revirtiendo toda la carga (**rollback completo**) y devolviendo la lista exacta de errores.

---

### 🧪 3.7. Archivos de Pruebas Automatizadas (`src/test/`)

#### 📄 [`backend/src/test/resources/application-test.properties`](./backend/src/test/resources/application-test.properties)
- Configura H2 en memoria (`MODE=MySQL;DATABASE_TO_LOWER=TRUE`) con `ddl-auto=create-drop` para ejecutar las pruebas en segundos sin necesitar un servidor MySQL levantado.

#### 📄 [`VulnerabilityRepositoryTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/VulnerabilityRepositoryTest.java)
- Batería de **10 pruebas de integración** (`@DataJpaTest`) con JUnit 5 y AssertJ que verifica:
  1. Filtro vacío (devuelve todas).
  2. Filtro por severidad (`CRITICA`).
  3. Filtro por estado (`PENDIENTE_REMEDIACION`).
  4. Filtro por activo afectado (cruce N:M).
  5. Filtro por responsable asignado (`assignedToUserId`).
  6. Filtro por rango CVSS (`8.0` a `10.0`).
  7. Filtrado combinado completo con los 5 criterios.
  8. Combinación sin coincidencias (lista vacía sin errores).
  9. Agregación del dashboard por estado (`countGroupedByStatus`).
  10. Agregación del dashboard por severidad (`countGroupedBySeverity`).

#### 📄 [`InitialDatasetsIntegrityTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/data/InitialDatasetsIntegrityTest.java)
- Prueba automática sobre los 4 JSON reales de [`data/`](./data/) (`providers.json`, `actives.json`, `users.json`, `vulnerabilities.json`) que garantiza:
  - Mínimo **20 vulnerabilidades** sin `cve_id` duplicados y con activos existentes.
  - Proveedores vinculados por FK existentes y los **3 roles obligatorios** (`ADMIN`, `ANALYST`, `VIEWER`) con hashes BCrypt reales validados con `BCryptPasswordEncoder`.
  - **Coherencia estricta CVSS:** versión (`3.1`/`4.0`) ↔ prefijo del vector (`CVSS:3.1/` o `CVSS:4.0/`) ↔ puntuación (`0.0–10.0`) ↔ severidad cualitativa oficial.

#### 📄 [`SchemaValidationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/database/SchemaValidationTest.java)
- Ejecuta `database/schema.sql` en H2 y obliga a Hibernate a validarlo con `ddl-auto=validate`, comprobando además persistencia completa con `CvssVersionConverter` y enums.

#### 📄 [`VulnerabilityImportServiceTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportServiceTest.java)
- Verifica la importación real de las 20 vulnerabilidades de `data/vulnerabilities.json`, su idempotencia en una segunda pasada y el **rollback completo** cuando un registro tiene incoherencia CVSS o apunta a un activo inexistente.

#### 📄 [`VulnerabilityServiceTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/service/VulnerabilityServiceTest.java)
- Batería de **8 pruebas unitarias** sobre `VulnerabilityServiceImpl` (búsquedas, alta, duplicados, transición de estado con comentario tipado y conteos del dashboard).

---

### 🔐 3.8. Seguridad JWT/RBAC, DAO JDBC y Capa REST (`security/`, `repository/jdbc/`, `web/`)

#### 📄 [`security/`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java)
- `CustomUserDetailsService`, `JwtService`, `JwtAuthenticationFilter` y `SecurityConfig`: autentican con BCrypt, emiten tokens JWT HMAC-SHA256 (1 h), desactivan sesiones en servidor (`STATELESS`), devuelven errores JSON `401`/`403` y bloquean escrituras al rol `VIEWER`.

#### 📄 [`DashboardJdbcDao.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDao.java)
- Ejecuta consultas SQL nativas mediante `JdbcTemplate` sobre `vulnerabilities`, `assets`, `tic_providers` y `cvss_assessments` (`WHERE is_current = TRUE`) para alimentar `GET /api/dashboard/summary`.

#### 📄 [`GlobalExceptionHandler.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/advice/GlobalExceptionHandler.java) y Controladores (`web/controller/`)
- **`AuthController`:** `POST /api/auth/login` con emisión de JWT y auditoría.
- **`AssetController`:** `GET/POST/PUT /api/assets` con DTOs validados (`@Valid`).
- **`VulnerabilityController`:** búsqueda paginada con filtros, detalle por ID, alta con CVSS, `PATCH /{id}/status` con evidencia obligatoria, `POST /{id}/assessment` y `POST /import` (JSON o multipart).
- **`DashboardController`:** `GET /api/dashboard/summary`.
- **`TicProviderController`:** `GET/POST/PUT /api/providers` y `GET /api/providers/{id}/report` (regla DORA `"EN_RIESGO"`).
- **`AsyncJobController`:** `POST /api/jobs/import`, `POST /api/jobs/report` (`202 Accepted`), `GET /api/jobs/{jobId}` y `GET /api/jobs/metrics`.
- Verificados mediante [`DashboardJdbcDaoTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDaoTest.java), [`ApiSecurityAndEndpointsIntegrationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/web/ApiSecurityAndEndpointsIntegrationTest.java), [`TicProviderControllerTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/controller/TicProviderControllerTest.java) y [`AsyncJobsIntegrationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/web/AsyncJobsIntegrationTest.java).

---

### ⚡ 3.9. Concurrencia (`concurrency/`) y Colección Postman (`backend/tests/`)

#### 📄 [`ConcurrencyConfig.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyConfig.java) y [`AsyncTaskService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/AsyncTaskService.java)
- Crea un pool fijo `ExecutorService` de 4 hilos (`vulnfollowup-worker-N`) para procesar importaciones JSON e informes resumen sin bloquear las peticiones HTTP, registrando trazas limpias y auditoría en `audit_logs`.

#### 📄 [`ConcurrentMetricsRegistry.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsRegistry.java)
- Recurso compartido protegido con `ReentrantLock` que garantiza invariantes compuestas exactas bajo acceso concurrente (demostrado frente a una versión sin sincronización en [`ConcurrencyRaceConditionTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyRaceConditionTest.java)).

#### 📄 [`VulnFollowUp.postman_collection.json`](./backend/tests/VulnFollowUp.postman_collection.json) y [`VulnFollowUp.local.postman_environment.json`](./backend/tests/VulnFollowUp.local.postman_environment.json)
- Colección Postman lista para importar y ejecutar contra `https://localhost:8443` verificando login con los 3 roles, RBAC (`401`/`403`/`400`), proveedores TIC, activos, vulnerabilidades, importación con rollback, concurrencia y dashboard.

---

## 🔄 4. Resumen Rápido: ¿Cómo viaja una petición de búsqueda?

Para tu defensa oral, este es el flujo cuando un usuario filtra vulnerabilidades en la pantalla:

```text
1. El usuario marca en la pantalla: "Vulnerabilidades CRÍTICAS en API de Pagos asignadas al analista 2".
                            │
                            ▼
2. El sistema empaqueta los filtros en el DTO inmutable:
   VulnerabilityFilter(severity = CRITICA, status = null, assetId = 1, assignedToUserId = 2, minScore = null, maxScore = null)
                            │
                            ▼
3. Se entrega a: VulnerabilityService.searchVulnerabilities(filter)
                            │
                            ▼
4. El servicio delega en: VulnerabilityRepository.findByFilter(filter)
                            │
                            ▼
5. VulnerabilitySpecification construye la Specification:
   - assignedToUserId != null -> root.assignedTo.id = ?
   - assetId != null          -> INNER JOIN assets WHERE asset.id = ?
   - severity != null         -> INNER JOIN cvss_assessments WHERE severity = ?
   - status == null           -> se ignora
   - Activa query.distinct(true) para evitar duplicados
                            │
                            ▼
6. Hibernate genera la consulta SQL parametrizada y segura, y MySQL devuelve los resultados limpios.
```

---

## 🎓 5. Explicación desde Cero de los 6 Pilares Tecnológicos (Sin Conocimientos Previos)

> Esta sección explica cada tecnología y concepto del proyecto en lenguaje cotidiano, sin dar nada por sabido, conectando cada idea con los archivos reales del backend.

### 🛡️ 5.1. Ciberseguridad, Estándar CVSS (v3.1 / v4.0) y Marco Normativo DORA

#### La analogía: el taller de mantenimiento de un banco
Imagina un banco enorme que tiene cientos de puertas, cajas fuertes, cajeros y aplicaciones web. Cada día aparecen **grietas o fallos de seguridad** en programas que usa el banco (una cerradura defectuosa, una ventana mal cerrada). A cada uno de esos fallos de software se le llama **vulnerabilidad**.

- **CVE (*Common Vulnerabilities and Exposures*):** es como el **DNI internacional** de un fallo famoso. En vez de decir *"ese fallo grave que salió en 2021 en el programa Log4j"*, todo el mundo lo llama **`CVE-2021-44228`**. Cuando el fallo es propio de nuestra empresa y no está en internet, le ponemos nuestro código interno (por ejemplo `VFU-2026-001`).
- **CVSS (v3.1 y v4.0):** imagina que tienes 200 grietas en el edificio y solo 2 técnicos. ¿Cuál arreglas primero? **CVSS** es el **termómetro oficial** (de `0.0` a `10.0`) que mide lo grave que es un fallo:
  - `0.0` → **NINGUNA** (solo un aviso).
  - `0.1 a 3.9` → **BAJA** (un rasguño).
  - `4.0 a 6.9` → **MEDIA** (molesto, pero difícil de aprovechar).
  - `7.0 a 8.9` → **ALTA** (peligroso, hay que correr).
  - `9.0 a 10.0` → **CRÍTICA** (emergencia total, alguien podría entrar desde internet sin contraseña).
  - Además de la nota, CVSS incluye una **fórmula de letras llamada vector** (por ejemplo `CVSS:3.1/AV:N/AC:L/...`) que resume en una línea cómo se ataca el fallo (*¿desde internet?, ¿hace falta contraseña?, ¿roba datos?*). La versión **4.0** es la actualización más moderna de la **3.1**, y nuestra aplicación entiende y valida las dos mediante [`CvssValidator`](./backend/src/main/java/es/nebrija/vulnfollowup/service/validation/CvssValidator.java).
- **DORA (Reglamento Europeo 2022/2554):** es una **ley de la Unión Europea** para bancos y empresas financieras. Les dice: *"No basta con arreglar fallos; tienes que poder **demostrarle a un inspector** cuándo encontraste cada fallo, quién lo arregló, qué prueba dejó escrita y qué empresas externas (**proveedores TIC**, como tu empresa de alojamiento en la nube) podrían ponerte en peligro si tienen contratos caducados o fallos graves sin arreglar."*
- **Ciclo de remediación:** es la "vida" de un fallo desde que entra hasta que se cierra:  
  `ABIERTA` (recién detectada) → `PENDIENTE_REMEDIACION` (ya estamos trabajando en arreglarla) → `RESUELTA` (parche aplicado) → `CERRADA` (comprobado y archivado).

> **En una frase:** *VulnFollowUp es el cuaderno de control inteligente que ayuda a un banco a saber qué fallos tiene, cuáles son más graves (CVSS), qué empresas externas se ven afectadas y dejar pruebas de todo para cumplir la ley europea DORA.*

---

### 🗄️ 5.2. Acceso a Datos, SQL, JPA / Hibernate y JDBC

#### La analogía: el almacén y los traductores
Cuando cierras un programa en Java, todo lo que estaba en la memoria RAM desaparece. Para que los datos no se pierdan, los guardamos en una **Base de Datos** (**MySQL**), que es como un archivo gigante lleno de hojas de Excel muy estrictas llamadas **tablas** (`users`, `assets`, `vulnerabilities`, `tic_providers`, etc., definidas en [`database/schema.sql`](./database/schema.sql)).

- **SQL** es el idioma que entiende la base de datos (*"dame todas las filas de `vulnerabilities` donde el estado sea `ABIERTA`"*).
- **Normalización (3FN) y relaciones:** en vez de escribir el teléfono y contrato de `HostingSur S.L.` repetido en 50 servidores distintos (si cambia el teléfono tendrías que cambiarlo en 50 sitios), guardas `HostingSur S.L.` **una sola vez** en `tic_providers` y en cada servidor solo pones un número que apunta a él (**clave foránea / FK**). Y si un fallo afecta a varios servidores y un servidor tiene varios fallos (**relación muchos a muchos, N:M**), creas una tabla puente (`vulnerability_assets`) que solo guarda parejas *"fallo X ↔ servidor Y"*.

#### ¿Por qué existen JPA / Hibernate y JDBC?
Java piensa en **objetos** (un objeto `Vulnerability` con su lista de `Asset`). MySQL piensa en **tablas y filas**. Alguien tiene que traducir entre los dos mundos:

1. **JDBC (`JdbcTemplate`):** es hablar **SQL a pelo** directamente con la base de datos. Es súper rápido y directo, perfecto para resúmenes numéricos (como contar cuántos fallos hay por gravedad en [`DashboardJdbcDao`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDao.java)), pero si lo usaras para todo tendrías que escribir a mano cientos de líneas aburridas convirtiendo cada columna SQL en un objeto Java.
2. **JPA / Hibernate (ORM = *Object-Relational Mapping*):** es un **traductor automático**. Tú escribes una clase Java normal (llamada **Entidad**, como [`Vulnerability.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/Vulnerability.java)) y le pegas pegatinas llamadas **anotaciones** (`@Entity`, `@Table`, `@Column`, `@ManyToMany`). Hibernate lee esas pegatinas y escribe el SQL por ti automáticamente.
   - **Repositorios (Spring Data JPA):** son tus ayudantes de almacén. Solo escribes el nombre del método en inglés (por ejemplo `findByCveId("CVE-2024-3094")`) y Spring fabrica la consulta SQL solo.
   - **Criteria API (`VulnerabilitySpecification`):** es un "constructor de filtros con piezas de Lego". Si el usuario solo marca "gravedad CRÍTICA", añade solo ese filtro; si marca además "activo 1" y "nota entre 8 y 10", junta todas las piezas de forma segura para que nadie pueda colar código malicioso (**inyección SQL**).
   - **Transacciones (`@Transactional` y *Rollback*):** imagina una transferencia bancaria: quitas 100 € de la cuenta A y los pones en la cuenta B. Si se va la luz a mitad, no puede desaparecer el dinero: **o se hace todo, o no se hace nada**. Eso es una transacción. Cuando [`VulnerabilityImportService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportService.java) importa un archivo con 20 vulnerabilidades y la número 18 tiene un error, el **rollback** deshace automáticamente las 17 anteriores para que la base de datos nunca quede "a medias".

> **En una frase:** *Usamos JPA/Hibernate como traductor automático para guardar y buscar objetos Java en MySQL con transacciones seguras, y usamos JDBC puro donde necesitamos cuentas matemáticas ultrarrápidas para el panel de resumen.*

---

### 🌐 5.3. API REST, DTOs y Códigos HTTP

#### La analogía: el camarero de un restaurante
Nuestro **Backend** (Spring Boot en Java) es la **cocina**. La **Web** (React en `desktop-client/`) y la **App Android** (Kotlin en `android-app/`) son los **clientes sentados en las mesas**. Los clientes nunca entran en la cocina ni tocan la nevera (MySQL): hablan con el camarero usando pedidos estándar.

- **API REST:** es la **carta del restaurante** y las reglas para pedir por internet usando direcciones web (**URLs**) y 4 verbos principales (**métodos HTTP**):
  - **`GET`** = *«Enséñame esto»* (solo leer, ej. `GET /api/vulnerabilities`).
  - **`POST`** = *«Crea algo nuevo»* (ej. `POST /api/assets` para registrar un servidor).
  - **`PUT`** = *«Reemplaza/actualiza esto entero»* (ej. `PUT /api/assets/1`).
  - **`PATCH`** = *«Cambia solo un trocito concreto»* (ej. `PATCH /api/vulnerabilities/1/status` para cambiar solo el estado y dejar una nota).
- **JSON:** es el idioma ligero de texto con llaves `{ "cveId": "CVE-2024-3094", "baseScore": 10.0 }` en el que viajan los pedidos y respuestas entre el servidor, la web y Android.
- **DTO (*Data Transfer Object*):** son **bandejas limpias** que el camarero lleva a la mesa. ¿Por qué no llevamos directamente la olla de la cocina (la entidad `User` de la base de datos) a la mesa?
  1. Porque la entidad `User` tiene dentro la contraseña cifrada (`passwordHash`), y ¡jamás queremos enviarla por internet!
  2. Porque en la bandeja de entrada (`RequestDto`) ponemos reglas automáticas (`@Valid`, `@NotBlank`: *"no aceptes un cambio de estado si el comentario viene vacío"*).
- **Códigos de estado HTTP:** son los números de 3 cifras con los que el servidor responde al instante qué ha pasado (centralizados en [`GlobalExceptionHandler`](./backend/src/main/java/es/nebrija/vulnfollowup/web/advice/GlobalExceptionHandler.java)):
  - **`200 OK`**: todo salió bien.
  - **`201 Created`**: he creado el nuevo registro que pediste.
  - **`202 Accepted`**: he recibido tu tarea pesada y la estoy haciendo en segundo plano, ya te aviso.
  - **`400 Bad Request`**: *culpa tuya*, me mandaste datos mal escritos o incompletos (ej. una nota CVSS `9.8` con etiqueta `BAJA`).
  - **`401 Unauthorized`**: *¿quién eres?* No has iniciado sesión o tu pase caducó.
  - **`403 Forbidden`**: *sé quién eres, pero aquí no puedes pasar* (ej. un usuario solo-lectura intentando crear un servidor).
  - **`404 Not Found`**: lo que buscas no existe (ej. vulnerabilidad `#999`).
  - **`409 Conflict`**: ya existe otro igual (ej. dos servidores con el mismo nombre).

> **En una frase:** *La API REST permite que la web y el móvil pidan datos al servidor en JSON mediante URLs claras, usando DTOs como bandejas seguras y códigos HTTP numéricos para indicar éxito o error.*

---

### 🔐 5.4. Seguridad, HTTPS/SSL, BCrypt, JWT, RBAC y CORS

#### La analogía: un edificio de oficinas con túnel blindado y tarjetas de acceso
Imagina que mandas tu contraseña y los fallos secretos de un banco por internet. Sin protección, cualquiera conectado al mismo Wi-Fi podría leerlo como una postal sin sobre.

1. **HTTPS / SSL (TLS) y el certificado `.p12`:** es meter todas las cartas dentro de un **túnel blindado e indescifrable** antes de que salgan de tu móvil o navegador hasta el servidor (`https://localhost:8443`). El archivo **keystore `.p12`** (que generamos en local con `keytool` y **jamás subimos a GitHub**) contiene la llave privada del servidor que hace posible ese cifrado.
2. **BCrypt (contraseñas hasheadas):** en la base de datos **nunca** guardamos `"Admin1234!"`. La pasamos por una trituradora matemática unidireccional (**BCrypt**) que la convierte en algo como `$2a$10$48aSwVyb...`. Nadie puede deshacerla para leer la contraseña original; cuando el usuario inicia sesión, trituramos lo que teclea y comprobamos si encaja.
3. **JWT (*JSON Web Token*):** cuando haces login (`POST /api/auth/login`) con usuario y contraseña correctos, el portero del edificio te entrega una **pulsera o tarjeta VIP firmada con un sello imposible de falsificar** (válida durante 1 hora, generada en [`JwtService`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtService.java)). En cada petición siguiente (desde la web o desde Android), enseñas tu tarjeta en la cabecera `Authorization: Bearer <token>`. El servidor mira el sello con su clave secreta: si es auténtica y no ha caducado, te deja pasar **sin tener que recordar sesiones en memoria** (*stateless*).
4. **RBAC (*Role-Based Access Control*):** tu tarjeta VIP lleva escrito tu **rol**, y el servidor en [`SecurityConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java) (nunca solo el diseño de la pantalla) decide qué puertas puedes abrir:
   - **`VIEWER`** (invitado / auditor): puede **mirar** todo (`GET`), pero si intenta tocar o crear algo (`POST`/`PUT`/`PATCH`) la puerta se cierra con un **`403 Forbidden`**.
   - **`ANALYST`** (técnico de seguridad): puede ver todo, crear/editar activos y vulnerabilidades, cambiar estados con evidencias y lanzar importaciones, pero **no** puede dar de alta ni modificar proveedores TIC (`403`).
   - **`ADMIN`** (jefe de seguridad): tiene acceso completo, incluida la gestión de proveedores TIC (`POST`/`PUT /api/providers`).
5. **CORS:** es la lista de direcciones web amigas (ej. la SPA React en `http://localhost:5173`) a las que el navegador permite hablar con tu servidor, bloqueando que una web maliciosa cualquiera haga peticiones escondidas en tu nombre.

> **En una frase:** *HTTPS cifra el cable, BCrypt protege las contraseñas en disco, JWT es la tarjeta VIP firmada que demuestra quién eres en cada petición y RBAC comprueba en el servidor si tu rol tiene permiso para esa acción.*

---

### ⚡ 5.5. Concurrencia — PSP (`ExecutorService`, Condición de carrera y `ReentrantLock`)

#### La analogía: las cajas de un supermercado y el baño con pestillo
Imagina un supermercado con un único cajero. Si alguien llega con un carro de 500 productos (importar un archivo gigante o calcular un informe pesado), toda la cola de clientes que solo venía a comprar una barra de pan se queda congelada esperando.

1. **Hilos y `ExecutorService`:** en lugar de bloquear al servidor web, tenemos un **equipo fijo de 4 trabajadores en la trastienda** (`Executors.newFixedThreadPool(4)` en [`ConcurrencyConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyConfig.java), llamados `vulnfollowup-worker-1` a `4`). Cuando alguien pide importar un JSON pesado en `POST /api/jobs/import`:
   - El servidor le da inmediatamente un **ticket con código** (`jobId`) y responde **`202 Accepted`** (*"ya lo estoy haciendo atrás"*).
   - Uno de los 4 trabajadores lo procesa en paralelo mientras la web sigue rápida y fluida, y el usuario puede preguntar en `GET /api/jobs/{jobId}` si va en `PENDING`, `RUNNING`, `COMPLETED` o `FAILED`.
   - ¿Por qué un equipo fijo de 4 y no contratar un trabajador nuevo por cada cliente (`new Thread()`)? Porque si llegan 10.000 peticiones a la vez, crear 10.000 hilos colapsaría la memoria del ordenador.
2. **Condición de carrera (*Race Condition*) y pérdida de actualizaciones:** ahora imagina que 2 trabajadores comparten una pizarra donde apuntan el total de importaciones hechas hoy (ahora pone `5`):
   - El Trabajador A lee `5`.
   - En el mismo microsegundo, el Trabajador B también lee `5`.
   - El Trabajador A suma 1 y escribe `6`.
   - El Trabajador B suma 1 sobre el `5` que había leído y también escribe `6`.
   - ¡Se hicieron **2** importaciones pero la pizarra pone `6` en vez de `7`! Se ha **perdido una actualización**.
3. **`ReentrantLock` (el pestillo del baño):** para evitarlo, ponemos un **cerrojo** (`ReentrantLock`) alrededor de la pizarra en [`ConcurrentMetricsRegistry`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsRegistry.java). Antes de leer o escribir en las métricas, el trabajador echa el pestillo (`lock.lock()`), actualiza los contadores y la hora, y **siempre** abre el pestillo al salir dentro de un bloque `finally` (`lock.unlock()`), incluso si ocurre un error. Así ningún otro trabajador entra a medias y el resultado es siempre exacto al 100 %.

> **En una frase:** *`ExecutorService` delega tareas pesadas a 4 trabajadores en segundo plano para no congelar la app, y `ReentrantLock` pone un pestillo para que varios trabajadores nunca se pisen al actualizar datos compartidos.*

---

### 🧪 5.6. Pruebas Automatizadas (JUnit, H2, MockMvc y Postman)

#### La analogía: el simulador de vuelo y las pruebas de choque de un coche
Antes de entregar un coche, el fabricante no solo dice *"arranca bien en mi garaje"*: pasa pruebas automáticas de frenos, airbags y colisión cada vez que cambia una pieza. En software hacemos lo mismo ejecutando un solo comando (`.\mvnw.cmd test`), que lanza **41 pruebas automáticas** en menos de 1 minuto:

1. **Pruebas unitarias (JUnit 5 + Mockito):** prueban **una sola pieza aislada** (ej. [`VulnerabilityServiceTest`](./backend/src/test/java/es/nebrija/vulnfollowup/service/VulnerabilityServiceTest.java) o [`ConcurrencyRaceConditionTest`](./backend/src/test/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyRaceConditionTest.java)). Son rapidísimas porque no arrancan ni servidor ni base de datos. Con `ConcurrencyRaceConditionTest` demostramos de verdad que 8 hilos chocando sin pestillo pierden cuentas (`< 16.000`), y con `ReentrantLock` dan exactamente `16.000`.
2. **Pruebas de base de datos en memoria (H2 + `@DataJpaTest`):** en lugar de ensuciar un MySQL real, creamos una **base de datos de usar y tirar en la memoria RAM (H2)** que nace al empezar el test y desaparece al terminar. Ahí comprobamos los filtros Criteria API ([`VulnerabilityRepositoryTest`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/VulnerabilityRepositoryTest.java)) y que `database/schema.sql` encaja columna por columna con nuestras clases Java ([`SchemaValidationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/database/SchemaValidationTest.java)).
3. **Pruebas de integración web (`MockMvc` + `@SpringBootTest`):** simulan un navegador o un móvil real enviando peticiones HTTP `POST /api/auth/login`, `GET /api/vulnerabilities`, `POST /api/jobs/import`… Comprueban que sin token sale `401`, que un `VIEWER` recibe `403`, que un archivo JSON roto hace **rollback** real y que se escriben los registros en `audit_logs` ([`ApiSecurityAndEndpointsIntegrationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/web/ApiSecurityAndEndpointsIntegrationTest.java), [`AsyncJobsIntegrationTest`](./backend/src/test/java/es/nebrija/vulnfollowup/web/AsyncJobsIntegrationTest.java) y [`TicProviderControllerTest`](./backend/src/test/java/es/nebrija/vulnfollowup/controller/TicProviderControllerTest.java)).
4. **Postman (`backend/tests/*.json`):** es una herramienta visual donde ya dejamos guardada una lista de peticiones reales contra `https://localhost:8443` con comprobaciones automáticas en verde, para que el profesor o cualquier compañero pueda pulsar *Run* y ver todo el sistema funcionando en vivo.

> **En una frase:** *Las pruebas automatizadas son robots que prueban cada pieza del backend, la base de datos, los permisos de seguridad y la concurrencia cada vez que cambiamos código, garantizando que nada se ha roto.*

---

### 🔗 5.7. Cómo encajan las 6 piezas juntas en una sola historia

Cuando el analista **Diego** abre la app en su móvil o en la web y marca una vulnerabilidad crítica como **Resuelta**:
1. El móvil envía un **JSON** por un túnel cifrado **HTTPS** a la **API REST** (`PATCH /api/vulnerabilities/1/status`) llevando su tarjeta VIP **JWT** en la cabecera.
2. **Spring Security** verifica la firma del JWT, comprueba mediante **RBAC** que su rol `ANALYST` tiene permiso (si fuera `VIEWER`, devolvería `403`) y extrae su identidad del token.
3. El controlador valida el **DTO** (`@Valid`) para comprobar que el comentario de evidencia no viene vacío (si estuviera vacío, devolvería `400`).
4. El servicio abre una **transacción** con **JPA/Hibernate**, cambia el estado en **MySQL**, guarda la evidencia y registra el evento en `audit_logs` para cumplir la ley **DORA** (todo o nada).
5. Si además lanza una importación masiva o un informe, **`ExecutorService`** la procesa en segundo plano devolviendo `202 Accepted` y actualiza las métricas compartidas protegido por **`ReentrantLock`**.
6. Y nuestras **41 pruebas automatizadas** + la colección **Postman** demuestran en cualquier ordenador que todo ese circuito funciona sin fallos.

---

## 📚 6. Glosario Extendido de VulnFollowUp

### 6.1. Git, Maven y Entorno de Proyecto
- **`.gitkeep`**: archivo vacío convencional para obligar a Git a versionar directorios inicialmente vacíos.
- **`.gitignore`**: archivo de reglas que excluye de Git compilados (`target/`), dependencias (`node_modules/`), archivos locales de IDE y secretos (`.env`, `*.p12`, `*.key`).
- **`.env` / `.env.example`**: patrón de variables de entorno externalizadas; `.env` guarda valores reales locales (ignorado por Git) y `.env.example` es la plantilla versionada sin secretos.
- **Conventional Commits**: estándar de mensajes de commit (`feat(...)`, `fix(...)`, `docs(...)`) que facilita la trazabilidad y genera historial legible; `Closes #10` cierra automáticamente la issue en GitHub al hacer push a `main`.
- **`git rebase`**: reaplica tus commits locales encima de los nuevos commits de `origin/main`, manteniendo un historial lineal y limpio sin commits de *merge* innecesarios.
- **Maven (`pom.xml`)**: gestor de compilación y dependencias Java. El `<parent>` (`spring-boot-starter-parent`) actúa como **BOM (*Bill of Materials*)**, fijando versiones compatibles de todas las librerías.
- **Maven `<scope>`**: controla en qué fase está disponible una dependencia (`compile` por defecto; `runtime` solo al ejecutar, ej. `mysql-connector-j` y `jjwt-impl`; `test` solo en pruebas, ej. `h2` y `spring-security-test`).
- **Maven Wrapper (`mvnw` / `mvnw.cmd`)**: scripts versionados que descargan y ejecutan la versión exacta de Maven sin exigir instalarla en el ordenador del evaluador.

### 6.2. Bases de Datos Relacionales y SQL
- **DDL (*Data Definition Language*)**: sentencias que definen la estructura de la BD (`CREATE TABLE`, `ALTER TABLE`, `CREATE INDEX`, `CONSTRAINT`).
- **DML (*Data Manipulation Language*)**: sentencias que leen o modifican filas (`SELECT`, `INSERT`, `INSERT IGNORE`, `UPDATE`, `DELETE`).
- **3FN (Tercera Forma Normal)**: nivel de normalización donde cada columna depende únicamente de la clave primaria, eliminando duplicación de datos (ej. separar `tic_providers` de `assets`).
- **Clave subrogada (`BIGINT AUTO_INCREMENT`)**: identificador numérico artificial sin significado de negocio que sirve como `PRIMARY KEY` estable.
- **Clave compuesta (`PRIMARY KEY (vulnerability_id, asset_id)`)**: clave primaria formada por dos columnas que impide pares duplicados en tablas puente N:M.
- **Integridad referencial (`FOREIGN KEY`) y políticas `ON DELETE`**:
  - `ON DELETE RESTRICT`: prohíbe borrar el padre si existen hijos (usado en `tic_providers → assets` y `users → remediation_comments`).
  - `ON DELETE CASCADE`: borra automáticamente los hijos dependientes (usado en `vulnerabilities → cvss_assessments`, `remediation_comments` y `vulnerability_assets`).
  - `ON DELETE SET NULL`: deja la FK a `NULL` sin borrar la fila hija (usado en `users → vulnerabilities.assigned_to_user_id` y `audit_logs`).
- **Restricción `CHECK`**: validación a nivel de motor SQL que rechaza valores fuera de dominio (roles, estados, `base_score` entre `0.0` y `10.0`).
- **Idempotencia**: propiedad por la que ejecutar una operación varias veces produce el mismo resultado sin errores ni duplicados (`CREATE TABLE IF NOT EXISTS`, `INSERT IGNORE INTO`, importador omitiendo CVEs existentes).
- **Índice (`CREATE INDEX`)**: estructura de búsqueda (B-Tree) que acelera `WHERE`, `JOIN` y `GROUP BY` a costa de un pequeño sobrecoste en escrituras.
- **HikariCP**: pool de conexiones JDBC de alto rendimiento que mantiene conexiones abiertas reutilizables en lugar de reconectar en cada petición.
- **H2 (`MODE=MySQL`)**: base de datos SQL embebida en memoria RAM usada en pruebas automatizadas para aislar y acelerar los tests sin depender de un servidor MySQL levantado.

### 6.3. Java, Spring Boot, JPA / Hibernate y Acceso a Datos
- **ORM (*Object-Relational Mapping*) / JPA / Hibernate**: JPA (`jakarta.persistence`) es la especificación estándar de mapeo objeto-tabla en Java; Hibernate 6 es su implementación.
- **`@Entity` / `@Table` / `@Column`**: marcan una clase Java como tabla relacional y mapean cada atributo a su columna, longitud, nulabilidad y unicidad.
- **`AttributeConverter` (`@Converter(autoApply = true)`)**: traductor automático de JPA entre un tipo Java (`CvssVersion.V3_1`) y su valor SQL (`"3.1"`), usado cuando `@Enumerated(EnumType.STRING)` no coincide con el texto permitido en BD.
- **`@PrePersist` / `@PreUpdate`**: métodos *callback* que JPA ejecuta justo antes de insertar o actualizar una entidad.
- **`FetchType.LAZY` vs `FetchType.EAGER`**: `LAZY` carga relaciones bajo demanda (recomendado para evitar consultas masivas); `EAGER` las carga siempre inmediatamente.
- **`open-in-view=false` (OSIV)**: desactiva mantener abierta la sesión de Hibernate hasta el final de la respuesta HTTP; evita problemas *N+1* ocultos y obliga a mapear DTOs dentro de `@Transactional`.
- **`LazyInitializationException`**: error lanzado si intentas leer una colección `LAZY` fuera de una transacción activa (evitado mapeando a DTOs dentro del servicio).
- **Problema *N+1***: patrón ineficiente donde 1 consulta trae N padres y luego se lanzan N consultas extra para cargar los hijos de cada uno.
- **Spring Data JPA (`JpaRepository`)**: genera automáticamente las implementaciones CRUD y traduce nombres de métodos (*Derived Queries*, ej. `findByCveId`) a SQL.
- **JPQL (*Jakarta Persistence Query Language*)**: lenguaje de consulta orientado a clases y atributos Java (ej. `SELECT v.status, COUNT(v) FROM Vulnerability v GROUP BY v.status`), independiente del motor SQL.
- **Criteria API y `Specification` (`JpaSpecificationExecutor`)**: API tipada para construir `WHERE` y `JOIN` dinámicos en tiempo de ejecución usando parámetros preparados (`?`), haciendo imposible la **inyección SQL**.
- **DAO JDBC (`JdbcTemplate`)**: acceso directo a SQL nativo con mapeo ligero sin pasar por Hibernate, ideal para métricas agregadas (`DashboardJdbcDao`).
- **`@Transactional` y ACID**: envuelve un método en una transacción atómica (todo o nada). `readOnly = true` optimiza lecturas desactivando el *dirty checking* de Hibernate; ante `RuntimeException` (o `rollbackFor = Exception.class`), Spring ejecuta **rollback** automático.
- **Self-invocation (trampa de proxies AOP)**: si un método sin `@Transactional` llama a otro método `@Transactional` dentro de la misma clase (`this.otroMetodo()`), la llamada no pasa por el proxy de Spring y la transacción no se abre.
- **`record` (Java 16+)**: clase inmutable concisa ideal para DTOs y filtros (`VulnerabilityFilter`, `ImportReport`, `LoginRequestDto`).
- **`BigDecimal`**: clase Java de precisión decimal exacta (imprescindible para puntuaciones CVSS o importes, evitando imprecisiones binarias de `float`/`double`).
- **`EnumMap`**: implementación de `Map` especializada para claves `enum` respaldada por un array interno (más rápida y compacta que `HashMap`).

### 6.4. Seguridad, HTTPS/SSL, JWT y RBAC
- **HTTPS / TLS / SSL**: protocolo HTTP cifrado en tránsito mediante TLS. Impide escuchar contraseñas o tokens en la red (*sniffing* / *MitM*).
- **Keystore `PKCS12` (`.p12`) y `keytool`**: archivo contenedor estándar que guarda la clave privada y el certificado X.509 del servidor; `keytool` es la utilidad del JDK para generarlo en local.
- **SAN (*Subject Alternative Name*)**: extensión del certificado X.509 que declara los nombres DNS e IPs válidos (`localhost`, `127.0.0.1`); obligatoria en clientes modernos.
- **BCrypt (`BCryptPasswordEncoder`)**: función de hash criptográfica unidireccional y deliberadamente lenta con *salt* aleatorio incorporado para almacenar contraseñas de forma segura.
- **JWT (*JSON Web Token*)**: token compacto en 3 partes Base64Url (`header.payload.signature`) firmado con **HMAC-SHA256** (`HS256`). Es *stateless* (el servidor verifica la firma sin consultar sesiones en RAM). Importante: está **firmado** (integridad), no cifrado (no meter secretos en el payload).
- **`OncePerRequestFilter`**: clase base de filtros Servlet que garantiza ejecutarse exactamente una vez por petición HTTP (`JwtAuthenticationFilter`).
- **RBAC (*Role-Based Access Control*)**: control de acceso por roles en servidor (`ADMIN`, `ANALYST`, `VIEWER`). Nunca se confía solo en ocultar botones en el frontend.
- **CORS (*Cross-Origin Resource Sharing*)**: mecanismo del navegador que controla qué orígenes externos (ej. `http://localhost:5173`) pueden invocar la API REST.
- **CSRF (*Cross-Site Request Forgery*)**: ataque que abusa de cookies enviadas automáticamente por el navegador; se desactiva en APIs *stateless* que autentican únicamente por cabecera `Authorization: Bearer`.
- **Mass Assignment**: vulnerabilidad que ocurre cuando se deserializa directamente JSON de entrada sobre una `@Entity`, permitiendo al atacante inyectar campos internos (`id`, `role`). Se mitiga usando DTOs específicos.

### 6.5. API REST, DTOs y Códigos HTTP
- **DTO (*Data Transfer Object*)**: objeto ligero diseñado exclusivamente para transportar datos de entrada (`RequestDto`) o salida (`ResponseDto`) desacoplado del modelo de BD.
- **Bean Validation (`@Valid`)**: validación declarativa de DTOs (`@NotBlank`, `@NotNull`, `@Size`, `@DecimalMin`, `@NotEmpty`) que rechaza peticiones mal formadas antes de llegar al servicio.
- **`@RestControllerAdvice`**: interceptor global (`GlobalExceptionHandler`) que traduce excepciones Java a respuestas JSON uniformes (`ApiErrorDto`).
- **Códigos HTTP usados en VulnFollowUp:**
  - `200 OK`: lectura, login, actualización o importación síncrona correcta.
  - `201 Created`: recurso nuevo creado (`POST /api/assets`, `POST /api/providers`, `POST /api/vulnerabilities`, `POST /assessment`).
  - `202 Accepted`: tarea pesada aceptada y encolada en `ExecutorService` (`POST /api/jobs/import`, `POST /api/jobs/report`).
  - `400 Bad Request`: error de validación `@Valid`, evidencia vacía, CVSS incoherente o rollback en importación JSON.
  - `401 Unauthorized`: credenciales incorrectas, falta de token o JWT inválido/caducado.
  - `403 Forbidden`: usuario autenticado sin rol suficiente (ej. `VIEWER` intentando escribir o `ANALYST` intentando crear un proveedor TIC).
  - `404 Not Found`: recurso inexistente (`NoSuchElementException`).
  - `409 Conflict`: violación de restricción de unicidad en BD (`DataIntegrityViolationException`).

### 6.6. Concurrencia (PSP) y Pruebas Automatizadas
- **`ExecutorService` / Pool de hilos**: abstracción de `java.util.concurrent` que desacopla el envío de tareas (`submit`) de la gestión de hilos reutilizables (`newFixedThreadPool`).
- **Condición de carrera (*Race Condition*) / Pérdida de actualizaciones (*Lost Updates*)**: fallo de concurrencia en el que dos hilos leen el mismo valor simultáneamente, lo modifican y sobrescriben el resultado del otro perdiendo incrementos.
- **Sección crítica y exclusión mutua (`ReentrantLock`)**: bloque de código que accede a un recurso compartido y que solo un hilo puede ejecutar a la vez (`lock.lock(); try { ... } finally { lock.unlock(); }`).
- **Invariante compuesta**: relación lógica entre varias variables que debe mantenerse siempre coherente (ej. `totalImportsExecuted` y `totalVulnerabilitiesImported` actualizados juntos bajo el mismo cerrojo).
- **`ConcurrentHashMap`**: tabla hash segura para concurrencia que permite lecturas y escrituras paralelas sin bloquear todo el mapa.
- **`CountDownLatch`**: herramienta de sincronización que bloquea uno o varios hilos hasta que un contador llega a cero (usada para disparar todos los hilos a la vez en `ConcurrencyRaceConditionTest`).
- **Test unitario vs Slice Test vs Test de integración:**
  - *Unitario* (`@ExtendWith(MockitoExtension.class)` o JUnit 5 puro): rapidísimo, prueba lógica aislada sin levantar Spring ni BD (`VulnerabilityServiceTest`, `InitialDatasetsIntegrityTest`, `ConcurrencyRaceConditionTest`).
  - *Slice Test* (`@DataJpaTest`): levanta solo la capa JPA + H2 con rollback automático tras cada test (`VulnerabilityRepositoryTest`, `SchemaValidationTest`).
  - *Integración* (`@SpringBootTest` + `MockMvc`): arranca toda la aplicación (seguridad, filtros JWT, controladores, servicios, JDBC, Hibernate y `ExecutorService`) simulando peticiones HTTP reales (`ApiSecurityAndEndpointsIntegrationTest`, `AsyncJobsIntegrationTest`, `TicProviderControllerTest`, `VulnerabilityImportServiceTest`).

### 6.7. Ciberseguridad, Estándar CVSS y Marco Normativo DORA
- **CVE (*Common Vulnerabilities and Exposures*)**: catálogo público internacional de vulnerabilidades conocidas (ej. `CVE-2024-3094` XZ Utils, `CVE-2021-44228` Log4Shell).
- **CVSS (*Common Vulnerability Scoring System*) v3.1 y v4.0**: estándar de FIRST.org para cuantificar la gravedad técnica Base de una vulnerabilidad de `0.0` a `10.0` mediante un **vector** (ej. `CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H`) y su severidad cualitativa (`NINGUNA`, `BAJA`, `MEDIA`, `ALTA`, `CRITICA`).
- **DORA — Reglamento (UE) 2022/2554 (*Digital Operational Resilience Act*)**: normativa europea de resiliencia operativa digital para entidades financieras que exige control de vulnerabilidades, trazabilidad auditable de remediaciones (`remediation_comments` + `audit_logs`) y gobernanza de riesgos de **proveedores TIC terceros** (`tic_providers`, fechas de revisión contractual y evaluación automática `"CONFORME"` / `"EN_RIESGO"`).
- **Ciclo de remediación**: flujo de vida mínimo de una vulnerabilidad en la plataforma: `ABIERTA` → `PENDIENTE_REMEDIACION` → `RESUELTA` → `CERRADA`, dejando constancia auditable en cada transición.

---
*Documento actualizado para el repositorio oficial **VulnFollowUp** (Proyecto Intermodular 2.º DAM).*
