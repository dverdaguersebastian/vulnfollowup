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
    │           │   ├── VulnerabilityController.java      # CRUD, filtros, estado, assessment e import
    │           │   └── DashboardController.java          # GET /api/dashboard/summary
    │           └── dto/                                  # Records @Valid de entrada y salida HTTP
    │
    └── test/                                             # 9. Las pruebas para demostrar que no falla
        ├── resources/application-test.properties         # Configuración de base de datos volátil H2 (sin SSL)
        └── java/es/nebrija/vulnfollowup/
            ├── data/InitialDatasetsIntegrityTest.java    # Valida los 4 JSON de ../data/, BCrypt y CVSS
            ├── database/SchemaValidationTest.java        # Valida schema.sql frente a JPA con ddl-auto=validate
            ├── repository/VulnerabilityRepositoryTest.java # Batería de 10 pruebas Criteria/JPQL en H2
            ├── repository/jdbc/DashboardJdbcDaoTest.java # Pruebas SQL nativas del DAO JDBC
            ├── service/VulnerabilityServiceTest.java     # Pruebas unitarias Mockito de VulnerabilityServiceImpl
            ├── service/importer/VulnerabilityImportServiceTest.java # Pruebas de importación real + rollback
            └── web/ApiSecurityAndEndpointsIntegrationTest.java # Suite MockMvc de JWT, RBAC y endpoints REST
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
- Verificados mediante [`DashboardJdbcDaoTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDaoTest.java) y [`ApiSecurityAndEndpointsIntegrationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/web/ApiSecurityAndEndpointsIntegrationTest.java).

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
*Documento actualizado para el repositorio oficial **VulnFollowUp** (Proyecto Intermodular 2.º DAM).*
