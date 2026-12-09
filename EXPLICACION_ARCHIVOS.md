# 📖 Guía Masticada y Explicación Archivo por Archivo - VulnFollowUp (Proyecto Completo — Backend, Base de Datos, Web SPA, Android y Documentación)

> **Proyecto Intermodular · 2.º DAM (Curso 2026-2027)**  
> **Centro:** Instituto Nebrija de Formación Profesional  
> **Objetivo de este documento:** Explicar en un lenguaje sencillo y claro qué hace cada archivo del repositorio completo (**backend, base de datos, cliente web SPA, aplicación Android y documentación transversal**), cómo se comunican entre sí y **por qué se eligió cada archivo, tecnología y decisión de diseño frente a otras alternativas** (ideal para estudiar y defender los Bloques A, B y C).

---

## 💡 1. La analogía del Restaurante (¿Cómo funciona todo junto?)

Para no perderte entre tantas carpetas y nombres técnicos, imagina que **VulnFollowUp** es un **restaurante de alta cocina con servicio de sala, reparto móvil y carpeta de inspecciones sanitarias**:

1. **La Base de Datos (`database/` + MySQL 8.4):** Es la despensa y el almacén donde se guardan físicamente todos los datos normalizados.
2. **Las Entidades (`model/entity`):** Son los ingredientes clasificados (carne, verdura, salsa). En código, representan las filas de las tablas.
3. **Los Enums (`model/enums`):** Son las etiquetas fijas (ej. `"ACTIVO"`, `"CRITICA"`, `"ABIERTA"`). Evitan que alguien invente una etiqueta no permitida.
4. **Los Repositorios (`repository`):** Son los mozos de almacén. Son los únicos que tienen las llaves de la despensa. Si la cocina necesita algo, se lo pide a ellos con frases como *"dame las vulnerabilidades abiertas"* o *"cuenta cuántas hay por estado"*.
5. **El Filtro y la Especificación (`specification`):** Es la hoja de pedido personalizada. Si un cliente pide *"vulnerabilidades críticas de la API de pagos entre 8 y 10"*, este componente traduce la petición a SQL parametrizado y seguro contra *inyección SQL*.
6. **El Servicio (`service`):** Es el Chef principal. Recibe la comanda, comprueba que se cumplan las reglas (ej. no cambiar de estado sin dejar evidencia o validar la coherencia CVSS) y coordina las transacciones.
7. **La API REST y Seguridad (`web/` + `security/`):** Son el camarero y el control de puerta. Cifran el trayecto (**HTTPS/TLS**), verifican la tarjeta VIP (**JWT**) y el rol (**RBAC**) antes de pasar la comanda a cocina.
8. **Los Clientes de Sala (`desktop-client/` Web SPA y `android-app/` Android):** Son las mesas del restaurante y la app móvil de seguimiento. Nunca entran en la cocina ni tocan la base de datos: piden todo en JSON al mismo servicio HTTP/REST.
9. **La Carpeta de Auditoría y Negocio (`docs/`):** Es el archivador oficial exigido por **DORA**, Sostenibilidad, Digitalización, IPE II e Inglés (diagramas ER/BPMN, presupuestos, memorias, guiones y capturas).

---

## 🗺️ 2. Mapa Visual Completo del Repositorio

```text
vulnfollowup/
├── .env.example                                          # Plantilla de variables de entorno (sin secretos reales)
├── .gitignore                                            # Exclusiones: target/, node_modules/, .env, *.p12, dist/
├── BITACORA.md                                           # Diario cronológico de hitos, decisiones y correcciones
├── EXPLICACION_ARCHIVOS.md                               # Esta guía completa archivo por archivo y decisiones
├── README.md                                             # Documentación técnica principal en inglés (Ampliación de Inglés)
│
├── database/                                             # Persistencia SQL y diseño relacional (AD + SGE)
│   ├── schema.sql                                        # DDL MySQL 8 tablas, FKs, CHECKs, índices + SET NAMES utf8mb4
│   ├── data.sql                                          # DML idempotente (INSERT IGNORE): 3 usuarios, 3 proveedores, 5 activos
│   ├── DIAGRAMA_ER.md                                    # Modelo Entidad-Relación en Mermaid + diccionario de tablas
│   └── Diagrama_ER.png                                   # Exportación gráfica del diagrama ER para memoria y defensa
│
├── data/                                                 # Datasets iniciales JSON validados automáticamente (CU1)
│   ├── providers.json                                    # 3 proveedores TIC de prueba (DORA)
│   ├── actives.json                                      # 5 activos tecnológicos vinculados a proveedores
│   ├── users.json                                        # 3 cuentas demo con hashes BCrypt (ADMIN, ANALYST, VIEWER)
│   └── vulnerabilities.json                              # 20 vulnerabilidades (CVE + VFU) con CVSS v3.1/v4.0 y activos
│
├── backend/                                              # API REST, Persistencia, Seguridad y Concurrencia (Java 21 / Spring Boot 3.3.4)
│   ├── mvnw / mvnw.cmd                                   # Maven Wrapper para compilar/testear sin instalar Maven global
│   ├── pom.xml                                           # Dependencias (Web, Security, JPA, Validation, JJWT, MySQL, H2)
│   ├── tests/
│   │   ├── VulnFollowUp.postman_collection.json          # Colección Postman automatizada (6 bloques) contra HTTPS 8443
│   │   └── VulnFollowUp.local.postman_environment.json   # Variables locales y credenciales demo para Postman
│   └── src/
│       ├── main/
│       │   ├── resources/application.properties          # Puerto 8443, SSL PKCS12, JWT, CORS, DataSource MySQL y rutas JSON
│       │   └── java/es/nebrija/vulnfollowup/
│       │       ├── VulnFollowUpApplication.java          # Punto de entrada @SpringBootApplication
│       │       ├── model/enums/                          # Role, Criticality, Environment, AssetStatus, VulnerabilityStatus, CvssVersion, Severity
│       │       ├── model/converter/CvssVersionConverter.java # Conversor JPA CvssVersion <-> '3.1'/'4.0'
│       │       ├── model/entity/                         # User, TicProvider, Asset, Vulnerability, CvssAssessment, RemediationComment, AuditLog
│       │       ├── repository/                           # 7 JpaRepository + specification/ (Filter & Specification) + jdbc/DashboardJdbcDao.java
│       │       ├── security/                             # CustomUserDetailsService, JwtService, JwtAuthenticationFilter, SecurityConfig
│       │       ├── concurrency/                          # ConcurrencyConfig, ConcurrentMetricsRegistry (ReentrantLock), AsyncTaskService, DTOs
│       │       ├── service/                              # AuditLogService, AssetService, VulnerabilityService(+Impl), TicProviderService(+Impl), validation/CvssValidator, importer/
│       │       ├── controller/TicProviderController.java # Endpoints /api/providers y /api/providers/{id}/report
│       │       ├── dto/provider/                         # DTOs de entrada, salida y reporte DORA de proveedores TIC
│       │       └── web/                                  # advice/GlobalExceptionHandler, controller/ (Auth, Asset, Vulnerability, AsyncJob, Dashboard) y dto/
│       └── test/
│           ├── resources/application-test.properties     # Perfil H2 en memoria (MODE=MySQL, SSL desactivado en MockMvc)
│           └── java/es/nebrija/vulnfollowup/             # 11 clases de test (unitarios, @DataJpaTest, MockMvc, concurrencia, datasets)
│
├── desktop-client/                                       # Cliente Web / Escritorio SPA (React 19 + TypeScript + Vite 6 - DI)
│   ├── index.html                                        # Documento HTML raíz (#root) en UTF-8
│   ├── package.json                                      # Scripts dev/build/preview/test y dependencias mínimas (React + Vite + TS)
│   ├── package-lock.json                                 # Árbol exacto de versiones para builds reproducibles
│   ├── tsconfig.json                                     # TypeScript en modo estricto (noEmit, ES2022, react-jsx)
│   ├── vite.config.ts                                    # Servidor dev puerto 5173 + proxy inverso /api -> https://localhost:8443
│   └── src/
│       ├── main.tsx                                      # Montaje de React.StrictMode + estilos globales
│       ├── types.ts                                      # Contratos TypeScript alineados con los DTOs Java del backend
│       ├── i18n.ts                                       # Diccionario bilingüe ES/EN y lecturas de severidad (Tabla 2 PDF)
│       ├── utils/cvss.ts                                 # Umbrales CVSS, coherencia versión-vector-nota y exportación CSV/HTML/JSON
│       ├── api.ts                                        # Cliente REST tipado (JWT, filtros, CU2-CU5, SGE, async jobs, proxy /)
│       ├── api.test.mjs                                  # Tests nativos node:test (URL/proxy, RBAC, mapeo activos y reglas CVSS)
│       ├── styles.css                                    # Diseño accesible WCAG 2.1 AA (contraste, foco, tablas, modales, gráficos)
│       ├── App.tsx                                       # Shell de login + sidebar 4 pestañas + selector ES/EN + estado global
│       └── components/
│           ├── SeverityBadge.tsx                         # Insignia CVSS WCAG (color + ▲/◆/●/✓ + lectura sencilla) y StatusPill
│           ├── DashboardView.tsx                         # KPIs, gráficos SVG clicables por severidad/estado, exportaciones y job asíncrono
│           ├── VulnerabilitiesView.tsx                   # Tabla completa, filtros combinados, ordenación, alta CU3 e import JSON
│           ├── VulnerabilityDetailModal.tsx              # Detalle CVE + vector CVSS + activos + evidencias CU4 + nueva valoración
│           ├── VulnerabilityFormModal.tsx                # Formulario CU3 con indicador de coherencia CVSS en tiempo real
│           ├── AssetsView.tsx                            # Gestión CU2 de activos (filtros entorno/estado, alta, edición, activar/desactivar)
│           └── ProvidersView.tsx                         # Tabla SGE DORA, modal de informe por proveedor y CRUD solo ADMIN
│
├── android-app/                                          # Aplicación móvil nativa (Kotlin + Jetpack Compose - PMDM)
│   ├── gradlew / gradlew.bat                             # Gradle Wrapper reproducible
│   ├── build.gradle.kts / settings.gradle.kts / gradle.properties
│   └── app/
│       ├── build.gradle.kts                              # Config Android (minSdk 26, targetSdk 36, Compose Material 3, JUnit)
│       └── src/
│           ├── main/AndroidManifest.xml                  # Permiso INTERNET y usesCleartextTraffic="false" (HTTPS obligatorio)
│           ├── main/res/values/strings.xml               # Nombre y recursos de texto Android
│           ├── main/java/es/nebrija/vulnfollowup/mobile/
│           │   ├── ApiClient.kt                          # Cliente HTTPS nativo (HttpsURLConnection + JWT + JSONObject/JSONArray)
│           │   └── MainActivity.kt                       # Pantallas Compose: Login HTTPS, Vulnerabilidades y Proveedores DORA
│           └── test/java/es/nebrija/vulnfollowup/mobile/ApiClientTest.kt # Tests unitarios de parseo y roles en Kotlin
│
└── docs/                                                 # Documentación técnica y entregables de módulos transversales
    ├── MEMORIA_HITO_BLOQUE_DANI.md                       # Memoria técnica del bloque de UI/SGE/IPE
    ├── VulnFollowUp - Memoria Tecnica Hito Seguimiento (60-70%).pdf # Documento único PDF del hito
    ├── api/.gitkeep                                      # Espacio reservado para especificación OpenAPI/HTTP adicional
    ├── ui/                                               # Guía WCAG 2.1 AA, wireframes M1-M5, W1-W4 y MAPEO_PANTALLAS_ENDPOINTS.md
    ├── sge/                                              # GESTION_PROVEEDORES_TIC_BPMN.md, proceso_proveedores_tic.bpmn y .svg
    ├── english/                                          # TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md
    ├── ipe/                                              # Presupuesto (.xlsx), Viabilidad/Actas (.md) y Plan de Negocio/DAFO (.pdf)
    ├── digitalizacion/                                   # BORRADOR_DIGITALIZACION_DORA.md
    └── sostenibilidad/                                   # BORRADOR_SOSTENIBILIDAD_ODS.md, GUION_EXPOSICION_ORAL_SOSTENIBILIDAD.md y Memorias PDF
```

---

## 📂 3. Explicación Masticada de Todos y Cada Uno de los Archivos (y Por Qué Se Usó Cada Uno)

### 📦 3.1. Archivos de Configuración, Wrapper y Arranque (`backend/` y raíz)

#### 📄 [`mvnw.cmd`](./backend/mvnw.cmd) y [`mvnw`](./backend/mvnw)
- **Qué son:** El **Maven Wrapper** oficial del proyecto.
- **Para qué sirven:** Permiten que cualquier miembro del equipo o el tribunal ejecute `.\mvnw.cmd test` o `.\mvnw.cmd spring-boot:run` (Windows) o `./mvnw test` (Linux/macOS) sin tener Maven instalado en su equipo.
- **Por qué este archivo y no Maven global:** Exigir Maven preinstalado provoca errores de versión entre equipos. El wrapper fija la versión exacta de Maven y garantiza la reproducibilidad inmediata que evalúa el Bloque B.

#### 📄 [`pom.xml`](./backend/pom.xml)
- **Qué es:** El descriptor de proyecto y dependencias de Maven.
- **Para qué sirve:** Declara Java 21, Spring Boot `3.3.4` (`spring-boot-starter-parent`) y las librerías del backend: Spring Web, Spring Security, JJWT `0.12.6`, Spring Data JPA + Hibernate, Bean Validation, Jackson JSON, `mysql-connector-j` (`runtime`) y H2 (`test`).
- **Por qué Maven y no Gradle en backend (y Gradle en Android):** En Android Gradle Kotlin DSL es el estándar oficial de Google; en el backend Java/Spring Boot, Maven ofrece un `pom.xml` declarativo más simple, estándar en entorno docente y con gestión automática de versiones mediante `<parent>`.

#### 📄 [`.env.example`](./.env.example) y [`.gitignore`](./.gitignore)
- **`.env.example`:** Plantilla sin secretos reales que documenta las variables de entorno (`SERVER_PORT`, `SSL_ENABLED`, `SSL_KEYSTORE_PATH`, `JWT_SECRET`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, rutas `VFU_*_PATH`) y las credenciales académicas de demo (`Admin1234!`, `Analyst1234!`, `Viewer1234!`).
- **`.gitignore`:** Evita subir compilados (`target/`, `dist/`, `dist-entrega/`, `*.zip`), dependencias (`node_modules/`), claves privadas (`*.p12`, `*.key`) ni `.env` locales.
- **Por qué esta decisión:** El apartado 10 del enunciado prohíbe incluir secretos o claves privadas en el repositorio.

#### 📄 [`backend/src/main/resources/application.properties`](./backend/src/main/resources/application.properties)
- **Qué es:** El archivo de ajustes principales del servidor Spring Boot.
- **Para qué sirve:** Configura HTTPS en el puerto **`8443`** (`server.ssl.enabled=true` con almacén `PKCS12` en `./certs/vulnfollowup-keystore.p12`), los parámetros JWT y orígenes CORS (`http://localhost:5173`, `https://localhost:5173`, `http://localhost:3000`), la conexión externalizada a **MySQL** (`jdbc:mysql://localhost:3306/vulnfollowup_db`), el pool **HikariCP**, `spring.jpa.hibernate.ddl-auto=validate`, `spring.jpa.open-in-view=false` y las rutas a los JSON iniciales (`../data/*.json`).
- **Por qué esta decisión y no otra:**
  - Usar `${VAR:default}` externaliza credenciales en producción sin impedir arrancar en local.
  - Desactivar `open-in-view` evita consultas ocultas (*N+1*) fuera de transacción.
  - Dejar `ddl-auto=validate` (en lugar de `update` o `create`) garantiza que Hibernate valida las entidades frente a [`schema.sql`](./database/schema.sql) sin alterar el esquema en silencio.
  - No fijar `MySQLDialect` manualmente permite que Hibernate 6 autodetecte el dialecto tanto en MySQL 8.4 como en H2 durante los tests.

#### 📄 [`VulnFollowUpApplication.java`](./backend/src/main/java/es/nebrija/vulnfollowup/VulnFollowUpApplication.java)
- **Qué es:** La clase con el método `public static void main(String[] args)` anotada con `@SpringBootApplication`.
- **Para qué sirve:** Arranca el contenedor Tomcat embebido con TLS, inicializa Spring Security, los pools de hilos, HikariCP y todos los beans del backend.

---

### 🏷️ 3.2. Enums y Conversores (`model/enums/` y `model/converter/`)

Los *Enums* impiden valores inválidos o erratas y coinciden exactamente con las restricciones `CHECK` de [`schema.sql`](./database/schema.sql). **Por qué Enums y no `String` libres:** evitan estados imposibles en tiempo de compilación (ej. `"ABIERTO"` en lugar de `"ABIERTA"`).

- 📄 [`Role.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Role.java): `ADMIN`, `ANALYST`, `VIEWER`.
- 📄 [`Criticality.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Criticality.java): `BAJA`, `MEDIA`, `ALTA`, `CRITICA`.
- 📄 [`Environment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Environment.java): `PRODUCCION`, `PREPRODUCCION`, `DESARROLLO`.
- 📄 [`AssetStatus.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/AssetStatus.java): `ACTIVO`, `INACTIVO`, `MANTENIMIENTO`.
- 📄 [`VulnerabilityStatus.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/VulnerabilityStatus.java): `ABIERTA`, `PENDIENTE_REMEDIACION`, `RESUELTA`, `CERRADA`.
- 📄 [`CvssVersion.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/CvssVersion.java): `V3_1 ("3.1")`, `V4_0 ("4.0")`.
- 📄 [`Severity.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/enums/Severity.java): `NINGUNA`, `BAJA`, `MEDIA`, `ALTA`, `CRITICA`.
- 📄 [`CvssVersionConverter.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/converter/CvssVersionConverter.java): Implementa `AttributeConverter` (`@Converter(autoApply = true)`). **Por qué existe:** en Java un identificador no puede llamarse `3.1` (debe ser `V3_1`), pero la columna SQL solo acepta `'3.1'` o `'4.0'`; sin este conversor, `@Enumerated(EnumType.STRING)` guardaría `"V3_1"` y fallaría el `CHECK` de MySQL.

---

### 🏛️ 3.3. Entidades JPA (`model/entity/`): Los moldes de las tablas

Cada clase representa una tabla en Tercera Forma Normal (3FN). **Por qué entidades separadas de los DTOs:** las entidades modelan la integridad en BD y relaciones `LAZY`, mientras que los DTOs controlan qué entra y sale por HTTP.

- 📄 [`User.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/User.java) (`users`): Guarda `username`, `passwordHash` (BCrypt), `fullName`, `email`, `role` e `isActive`. Su `toString()` omite `passwordHash` por seguridad en logs.
- 📄 [`TicProvider.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/TicProvider.java) (`tic_providers`): Guarda los proveedores TIC externos, criticidad DORA, contrato, fechas y relación 1:N con `Asset`.
- 📄 [`Asset.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/Asset.java) (`assets`): Inventario de activos (`name` único), vínculo N:1 con `TicProvider` (opcional para servicios internos) y relación N:M con `Vulnerability`.
- 📄 [`Vulnerability.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/Vulnerability.java) (`vulnerabilities`): Entidad central (`cveId` único, ciclo de estado, fechas, `assignedTo`). Propietaria de la relación `@ManyToMany` con `Asset` (`vulnerability_assets`) y `@OneToMany` con cascada hacia `CvssAssessment` y `RemediationComment`.
- 📄 [`CvssAssessment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/CvssAssessment.java) (`cvss_assessments`): Guarda versión, vector Base, `BigDecimal baseScore` (`precision = 3, scale = 1`), severidad e indicador `isCurrent` para conservar histórico sin perder la valoración vigente.
- 📄 [`RemediationComment.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/RemediationComment.java) (`remediation_comments`): Trazabilidad auditable de evidencias (CU4) con `previousStatus` y `newStatus` tipados con `VulnerabilityStatus`.
- 📄 [`AuditLog.java`](./backend/src/main/java/es/nebrija/vulnfollowup/model/entity/AuditLog.java) (`audit_logs`): Registro inmutable de acciones (`LOGIN`, `CREATE_ASSET`, `UPDATE_STATUS`, `IMPORT_JSON`, `IMPORT_ASYNC`) con usuario e IP.

---

### 🗄️ 3.4. Repositorios (`repository/`) y DAO JDBC (`repository/jdbc/`)

**Por qué usar Spring Data JPA + un DAO JDBC dedicado en lugar de elegir solo uno:** JPA elimina el código repetitivo del CRUD y garantiza tipado fuerte, mientras que `JdbcTemplate` ejecuta SQL nativo directo para métricas agregadas (`GROUP BY`, `AVG`) de forma más rápida y con control total sobre la consulta.

- 📄 [`UserRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/UserRepository.java)
- 📄 [`TicProviderRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/TicProviderRepository.java)
- 📄 [`AssetRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/AssetRepository.java)
- 📄 [`CvssAssessmentRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/CvssAssessmentRepository.java)
- 📄 [`RemediationCommentRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/RemediationCommentRepository.java)
- 📄 [`AuditLogRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/AuditLogRepository.java)
- 📄 [`VulnerabilityRepository.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/VulnerabilityRepository.java): Extiende `JpaRepository` + `JpaSpecificationExecutor<Vulnerability>` y añade agregaciones JPQL (`countGroupedByStatus`, `countGroupedBySeverity`).
- 📄 [`DashboardJdbcDao.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDao.java): Ejecuta consultas SQL nativas mediante `JdbcTemplate` (`WHERE is_current = TRUE`) para `GET /api/dashboard/summary`, cumpliendo la demostración de JDBC puro junto a JPA.

---

### 🔍 3.5. Filtrado Dinámico Seguro (`repository/specification/`)

**Por qué Criteria API (`Specification`) y no concatenación de strings SQL ni 15 métodos en el repositorio:** con 5 filtros opcionales habría `2^5 = 32` combinaciones posibles de métodos `findBy...`. `Specification` construye solo los predicados activos y parametriza cada valor contra SQL Injection.

- 📄 [`VulnerabilityFilter.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/specification/VulnerabilityFilter.java): `record` inmutable con patrón `Builder` y validación *fail-fast* (`0.0 <= minScore <= maxScore <= 10.0`).
- 📄 [`VulnerabilitySpecification.java`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/specification/VulnerabilitySpecification.java): Activa `query.distinct(true)` para evitar duplicados al hacer `JOIN` con `assets` o `cvssAssessments` únicamente cuando se filtran esos campos.

---

### ⚙️ 3.6. Capa de Servicio (`service/`)

- 📄 [`AuditLogService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/AuditLogService.java): Centraliza el registro en `audit_logs` para evitar duplicar esta lógica en cada controlador o servicio.
- 📄 [`AssetService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/AssetService.java): Lógica CRUD de activos, asociación opcional con `TicProvider` y mapeo a `AssetResponseDto`.
- 📄 [`TicProviderService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/TicProviderService.java) y [`TicProviderServiceImpl.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/impl/TicProviderServiceImpl.java): Implementa la lógica de negocio SGE/DORA (marcar `EN_RIESGO` si un proveedor tiene fecha de revisión vencida o si es `CRITICA` con vulnerabilidades críticas abiertas, y generar el informe de pendientes por proveedor).
- 📄 [`VulnerabilityService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/VulnerabilityService.java) y [`VulnerabilityServiceImpl.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/impl/VulnerabilityServiceImpl.java): Orquestan altas, búsquedas, valoraciones CVSS y transiciones de estado bajo `@Transactional`, mapeando entidades a DTOs antes de salir de la sesión Hibernate.
- 📄 [`CvssValidator.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/validation/CvssValidator.java): Valida sintaxis oficial de vector v3.1/v4.0, coherencia versión–vector y correspondencia exacta `baseScore` ↔ `Severity`. **Por qué validarlo en Java aunque el frontend lo avise:** el servidor nunca puede confiar en el cliente (si alguien llama con `curl` o Postman con `9.8` y `BAJA`, debe recibir `400 Bad Request`).
- 📄 [`VulnerabilityImportService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportService.java), [`DatasetImportException.java`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/DatasetImportException.java) y DTOs (`VulnerabilityImportDto`, `CvssImportDto`, `ImportReport`): Carga masiva JSON idempotente (omite CVEs ya existentes) y atómica (`@Transactional(rollbackFor = Exception.class)`): si falla un solo registro, revierte todo el lote.

---

### 🔐 3.7. Seguridad HTTPS / JWT / RBAC (`security/`)

**Por qué JWT *stateless* + RBAC en Spring Security en lugar de sesiones por cookie (`JSESSIONID`):** la API atiende simultáneamente a una SPA web (`localhost:5173`) y a una app Android nativa; las cabeceras `Authorization: Bearer <token>` funcionan igual en ambos clientes sin estado en memoria ni problemas de cookies entre orígenes.

- 📄 [`CustomUserDetailsService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/security/CustomUserDetailsService.java): Adapta `User` de MySQL a `UserDetails` de Spring Security.
- 📄 [`JwtService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtService.java): Firma y verifica tokens JWT con `Keys.hmacShaKeyFor` (clave de ≥ 256 bits, caducidad 1 h) incluyendo `userId` y `role`.
- 📄 [`JwtAuthenticationFilter.java`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtAuthenticationFilter.java): Extiende `OncePerRequestFilter`, extrae el Bearer token y carga el `SecurityContext`.
- 📄 [`SecurityConfig.java`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java): Configura `STATELESS`, `BCryptPasswordEncoder(10)`, CORS explícito para el frontend, errores JSON homogéneos `401`/`403` y matriz RBAC (`VIEWER` solo `GET`, `ANALYST` gestión de activos/vulnerabilidades/jobs, `ADMIN` además alta/edición de proveedores TIC).

---

### 🌐 3.8. Capa REST: Controladores, DTOs y Excepciones (`web/`, `controller/`, `dto/`)

**Por qué DTOs (`record`) separados y `@RestControllerAdvice`:** evitan vulnerabilidades de *Mass Assignment*, impiden serializar `passwordHash` o proxies `LAZY` de Hibernate, y garantizan respuestas JSON uniformes (`ApiErrorDto`) ante cualquier error.

- 📄 [`GlobalExceptionHandler.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/advice/GlobalExceptionHandler.java): Traduce `MethodArgumentNotValidException`, `DatasetImportException`, `IllegalArgumentException`, `BadCredentialsException`, `AccessDeniedException`, `NoSuchElementException` y `DataIntegrityViolationException` a `400`, `401`, `403`, `404` y `409`.
- 📄 Controladores REST:
  - [`AuthController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AuthController.java) (`POST /api/auth/login`)
  - [`AssetController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AssetController.java) (`GET/POST/PUT /api/assets`)
  - [`VulnerabilityController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/VulnerabilityController.java) (`GET/POST /api/vulnerabilities`, detalle, `PATCH /{id}/status`, `POST /{id}/assessment`, `POST /import`)
  - [`DashboardController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/DashboardController.java) (`GET /api/dashboard/summary`)
  - [`TicProviderController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/controller/TicProviderController.java) (`GET/POST/PUT /api/providers`, `GET /{id}/report`)
  - [`AsyncJobController.java`](./backend/src/main/java/es/nebrija/vulnfollowup/web/controller/AsyncJobController.java) (`POST /api/jobs/import`, `POST /api/jobs/report`, `GET /api/jobs`, `GET /api/jobs/metrics`, `GET /api/jobs/{jobId}`)
- 📄 DTOs en `web/dto/` (`ApiErrorDto`, `AssetRequestDto`, `AssetResponseDto`, `CreateVulnerabilityRequestDto`, `CvssRequestDto`, `CvssResponseDto`, `DashboardSummaryDto`, `LoginRequestDto`, `LoginResponseDto`, `RemediationCommentDto`, `UpdateStatusRequestDto`, `VulnerabilityDetailDto`, `VulnerabilitySummaryDto`) y en `dto/provider/` (`ProviderRequestDto`, `ProviderResponseDto`, `ProviderAssetDto`, `ProviderPendingVulnerabilityDto`, `ProviderReportDto`).

---

### ⚡ 3.9. Concurrencia PSP (`concurrency/`), Tests Backend (`src/test/`) y Postman (`backend/tests/`)

- 📄 [`ConcurrencyConfig.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyConfig.java): Define un pool fijo de 4 hilos (`Executors.newFixedThreadPool(4)`, hilos `vulnfollowup-worker-N`). **Por qué un pool fijo y no `new Thread()` por petición:** limita el consumo de CPU/memoria ante picos de carga.
- 📄 [`ConcurrentMetricsRegistry.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsRegistry.java) y [`ConcurrentMetricsDto.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsDto.java): Recurso compartido protegido con `ReentrantLock` (`lock()`/`finally { unlock(); }`). **Por qué `ReentrantLock` y no `AtomicLong` sueltos:** permite proteger juntas varias variables relacionadas (*invariante compuesta*: contador de importaciones + total de vulnerabilidades + timestamp) en una única sección crítica.
- 📄 [`AsyncTaskService.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/AsyncTaskService.java), [`AsyncJobStatus.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/AsyncJobStatus.java), [`AsyncJobDto.java`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/AsyncJobDto.java): Gestiona tareas en segundo plano con seguimiento por `jobId` (`ConcurrentHashMap`) y estado `PENDING` → `RUNNING` → `COMPLETED` / `FAILED`.
- 📄 **Batería de tests (`src/test/`):**
  - [`application-test.properties`](./backend/src/test/resources/application-test.properties): Configura H2 en memoria (`MODE=MySQL`) sin SSL para ejecutar todos los tests en segundos sin requerir MySQL levantado.
  - [`SchemaValidationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/database/SchemaValidationTest.java): Ejecuta `schema.sql` y valida que JPA (`ddl-auto=validate`) casa columna por columna.
  - [`InitialDatasetsIntegrityTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/data/InitialDatasetsIntegrityTest.java): Valida los 4 JSON de `data/` (mínimo 20 vulnerabilidades, BCrypt real y coherencia CVSS).
  - [`VulnerabilityRepositoryTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/VulnerabilityRepositoryTest.java): 10 pruebas `@DataJpaTest` de Criteria API y agrupaciones JPQL.
  - [`DashboardJdbcDaoTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDaoTest.java): Pruebas del DAO JDBC nativo.
  - [`VulnerabilityServiceTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/service/VulnerabilityServiceTest.java) y [`TicProviderServiceTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/service/TicProviderServiceTest.java): Tests unitarios de reglas de negocio y regla DORA `EN_RIESGO`.
  - [`VulnerabilityImportServiceTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportServiceTest.java): Importación real e idempotencia + rollback atómico ante fallo.
  - [`ConcurrencyRaceConditionTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyRaceConditionTest.java): Demuestra en vivo la pérdida de actualizaciones sin sincronización frente al resultado exacto con `ReentrantLock`.
  - [`ApiSecurityAndEndpointsIntegrationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/web/ApiSecurityAndEndpointsIntegrationTest.java), [`TicProviderControllerTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/controller/TicProviderControllerTest.java) y [`AsyncJobsIntegrationTest.java`](./backend/src/test/java/es/nebrija/vulnfollowup/web/AsyncJobsIntegrationTest.java): Suite `MockMvc` end-to-end de JWT, RBAC, DORA, concurrencia y endpoints REST.
- 📄 [`VulnFollowUp.postman_collection.json`](./backend/tests/VulnFollowUp.postman_collection.json) y [`VulnFollowUp.local.postman_environment.json`](./backend/tests/VulnFollowUp.local.postman_environment.json): Suite Postman lista para demostrar la API en vivo contra `https://localhost:8443`.

---

### 🗃️ 3.10. Base de Datos y Datasets Iniciales (`database/` y `data/`)

- 📄 [`database/schema.sql`](./database/schema.sql): DDL completo con las 8 tablas en 3FN (`users`, `tic_providers`, `assets`, `vulnerabilities`, `vulnerability_assets`, `cvss_assessments`, `remediation_comments`, `audit_logs`), restricciones `CHECK`, políticas `ON DELETE` (`RESTRICT`/`CASCADE`/`SET NULL`), 4 índices de consulta y cabecera **`SET NAMES utf8mb4;`**.
  - **Por qué `SET NAMES utf8mb4;`:** garantiza que al inicializar Docker MySQL (`docker-entrypoint-initdb.d`) o ejecutar el script desde cualquier terminal, los acentos y la `ñ` se interpreten como UTF-8 real y no como *mojibake* (`validaciÃ³n`).
- 📄 [`database/data.sql`](./database/data.sql): Carga DML idempotente (`INSERT IGNORE INTO` + `SET NAMES utf8mb4;`) con 3 usuarios demo (hashes BCrypt coste 10), 3 proveedores TIC y 5 activos.
- 📄 [`database/DIAGRAMA_ER.md`](./database/DIAGRAMA_ER.md) y [`database/Diagrama_ER.png`](./database/Diagrama_ER.png): Documentación textual (Mermaid) y gráfica del modelo Entidad-Relación.
- 📄 [`data/providers.json`](./data/providers.json), [`data/actives.json`](./data/actives.json), [`data/users.json`](./data/users.json) y [`data/vulnerabilities.json`](./data/vulnerabilities.json): Datasets sintéticos/públicos reproducibles para CU1 y para demostrar la importación JSON transaccional de 20 vulnerabilidades.
  - **Por qué separar `database/data.sql` de `data/*.json`:** `data.sql` deja MySQL operativo en 1 segundo al levantar el contenedor, mientras que `data/vulnerabilities.json` permite demostrar en vivo el importador JSON transaccional y su rollback desde la API y la web.

---

### 💻 3.11. Cliente Web / Escritorio SPA (`desktop-client/`)

Construido con **React 19 + TypeScript estricto + Vite 6**, sin dependencias externas pesadas.

- 📄 [`desktop-client/package.json`](./desktop-client/package.json) y [`package-lock.json`](./desktop-client/package-lock.json): Definen solo `react` y `react-dom` en runtime y `vite`, `typescript`, `@vitejs/plugin-react` en desarrollo.
- 📄 [`desktop-client/tsconfig.json`](./desktop-client/tsconfig.json): Configura `"strict": true` y `"noEmit": true` para detectar errores de tipos antes de empaquetar.
- 📄 [`desktop-client/vite.config.ts`](./desktop-client/vite.config.ts): Levanta Vite en el puerto `5173` e incluye un **proxy inverso `/api` → `https://localhost:8443` (`secure: false`)**, permitiendo conectarse usando `/` en el login sin pelear con el certificado autofirmado en desarrollo.
- 📄 [`desktop-client/index.html`](./desktop-client/index.html) y [`src/main.tsx`](./desktop-client/src/main.tsx): Punto de entrada HTML UTF-8 y montaje de `<App />` con `styles.css`.
- 📄 [`desktop-client/src/types.ts`](./desktop-client/src/types.ts): Interfaces TypeScript exactas para todos los DTOs del backend (`DashboardSummary`, `VulnerabilityItem`, `VulnerabilityDetail`, `AssetItem`, `TicProviderItem`, `ProviderReport`, `ImportReport`, `AsyncJobItem`).
- 📄 [`desktop-client/src/i18n.ts`](./desktop-client/src/i18n.ts): Diccionario completo **Español / Inglés (`ES`/`EN`)** con los textos de la Tabla 2 del enunciado (explicación sencilla de cada severidad para el cliente), cumpliendo el requisito de *Ampliación de Inglés* sin añadir librerías pesadas de i18n.
- 📄 [`desktop-client/src/utils/cvss.ts`](./desktop-client/src/utils/cvss.ts): Implementa `computeSeverityFromScore()`, `checkCvssCoherence()` y exportadores puros en navegador (**CSV con BOM UTF-8**, **HTML imprimible a PDF** y **JSON**), tanto para vulnerabilidades como para informes DORA de proveedor.
- 📄 [`desktop-client/src/api.ts`](./desktop-client/src/api.ts): Cliente HTTP centralizado con `normalizeBaseUrl` (soporte URL directa o `/`), `loginAgainstApi` (JWT Bearer obligatorio), `mapVulnerabilityPage` (lectura de `affectedAssets ?? assets`), `parseApiError` (muestra detalles de validación `ApiErrorDto`) y llamadas tipadas para Dashboard, Vulnerabilidades, CU2, CU3, CU4, SGE y Jobs asíncronos.
- 📄 [`desktop-client/src/api.test.mjs`](./desktop-client/src/api.test.mjs): Pruebas unitarias ejecutadas con el runner nativo `node --test` (sin Jest/Vitest extra) sobre normalización de URL/proxy, roles RBAC, mapeo de activos y umbrales/coherencia CVSS.
- 📄 [`desktop-client/src/styles.css`](./desktop-client/src/styles.css): Hoja de estilos con contraste WCAG 2.1 AA, indicador `:focus-visible`, diseño responsive, tarjetas KPI, gráficos SVG, insignias, píldoras de estado y modales accesibles.
- 📄 [`desktop-client/src/App.tsx`](./desktop-client/src/App.tsx): Orquestador principal de sesión, selector `ES/EN`, navegación de 4 pestañas (`Dashboard`, `Vulnerabilidades`, `Activos TIC`, `Proveedores TIC`) y recarga sincronizada tras cada mutación.
- 📄 **Componentes modulares (`desktop-client/src/components/`):**
  - [`SeverityBadge.tsx`](./desktop-client/src/components/SeverityBadge.tsx): Renderiza `SeverityBadge` (color + símbolo `▲`/`◆`/`●`/`✓` + puntuación + lectura sencilla) y `StatusPill`.
  - [`DashboardView.tsx`](./desktop-client/src/components/DashboardView.tsx): 5 KPIs, 2 gráficos SVG interactivos (pulsar una barra navega a Vulnerabilidades filtrando por severidad o estado), exportación directa de abiertas/pendientes y botón para lanzar `POST /api/jobs/report`.
  - [`VulnerabilitiesView.tsx`](./desktop-client/src/components/VulnerabilitiesView.tsx): Barra con los 5 filtros obligatorios + buscador + ordenación, exportación CSV/HTML/JSON de la vista filtrada, botón de importación JSON y tabla completa con filas clicables.
  - [`VulnerabilityDetailModal.tsx`](./desktop-client/src/components/VulnerabilityDetailModal.tsx): Modal accesible (`role="dialog"`, `Escape`) que muestra descripción, **vector Base CVSS y versión**, activos afectados, historial de evidencias, formulario **CU4** (cambio de estado + evidencia obligatoria) y alta de valoración CVSS.
  - [`VulnerabilityFormModal.tsx`](./desktop-client/src/components/VulnerabilityFormModal.tsx): Formulario **CU3** de nueva vulnerabilidad con selector múltiple de activos e indicador de coherencia CVSS en vivo (no bloqueante para poder demostrar el `400 Bad Request` del servidor durante la defensa).
  - [`AssetsView.tsx`](./desktop-client/src/components/AssetsView.tsx): Inventario **CU2** con filtros por entorno/estado y modal de creación/edición más botón rápido de activar/desactivar (`ADMIN`/`ANALYST`).
  - [`ProvidersView.tsx`](./desktop-client/src/components/ProvidersView.tsx): Vista **SGE/DORA** con motivos de riesgo visibles, modal de informe de vulnerabilidades pendientes por proveedor (`GET /api/providers/{id}/report`) con exportación HTML y CRUD exclusivo para `ADMIN`.

---

### 📱 3.12. Aplicación Móvil Android (`android-app/`)

Desarrollada en **Kotlin + Jetpack Compose (Material 3)** para consultar y seguir vulnerabilidades y proveedores contra la misma API REST.

- 📄 [`android-app/gradlew`](./android-app/gradlew), [`gradlew.bat`](./android-app/gradlew.bat), [`build.gradle.kts`](./android-app/build.gradle.kts), [`settings.gradle.kts`](./android-app/settings.gradle.kts) y [`gradle.properties`](./android-app/gradle.properties): Configuración del proyecto Gradle reproducible con wrapper.
- 📄 [`android-app/app/build.gradle.kts`](./android-app/app/build.gradle.kts): Configura `minSdk = 26`, `targetSdk = 36`, Jetpack Compose Material 3 y JUnit 4 + `org.json` para tests unitarios.
- 📄 [`android-app/app/src/main/AndroidManifest.xml`](./android-app/app/src/main/AndroidManifest.xml): Solicita permiso `INTERNET`, desactiva copias de respaldo (`allowBackup="false"`) y bloquea tráfico sin cifrar (`usesCleartextTraffic="false"`).
- 📄 [`android-app/app/src/main/java/es/nebrija/vulnfollowup/mobile/ApiClient.kt`](./android-app/app/src/main/java/es/nebrija/vulnfollowup/mobile/ApiClient.kt): Cliente HTTPS nativo basado en `HttpsURLConnection` y `org.json` (`login` JWT, `fetchVulnerabilities`, `fetchProviders`, `parseVulnerabilitiesJson` leyendo `affectedAssets`).
- 📄 [`android-app/app/src/main/java/es/nebrija/vulnfollowup/mobile/MainActivity.kt`](./android-app/app/src/main/java/es/nebrija/vulnfollowup/mobile/MainActivity.kt): Interfaz Compose declarativa con pantalla de login HTTPS, listado de vulnerabilidades y listado de proveedores DORA con estados de carga/error.
- 📄 [`android-app/app/src/main/res/values/strings.xml`](./android-app/app/src/main/res/values/strings.xml) y [`ApiClientTest.kt`](./android-app/app/src/test/java/es/nebrija/vulnfollowup/mobile/ApiClientTest.kt): Recursos de cadena y tests unitarios de lógica de red y parseo JSON en JVM.

---

### 📚 3.13. Documentación, Prototipos y Módulos Transversales (`README.md`, `BITACORA.md`, `docs/`)

- 📄 [`README.md`](./README.md): Documentación principal del proyecto en inglés (arquitectura, requisitos, instalación, credenciales de prueba y módulos), exigida por *Ampliación de Inglés*.
- 📄 [`BITACORA.md`](./BITACORA.md): Registro cronológico de todo lo implementado, pruebas ejecutadas y decisiones técnicas del equipo.
- 📄 [`docs/ui/`](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md): Guía de estilo accesible [`00_guia_estilo_wcag.png`](./docs/ui/00_guia_estilo_wcag.png), capturas de wireframes móviles (`M1`–`M5`) y web (`W1`–`W4`), y [`MAPEO_PANTALLAS_ENDPOINTS.md`](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md) conectando cada pantalla con sus endpoints REST.
- 📄 [`docs/sge/`](./docs/sge/GESTION_PROVEEDORES_TIC_BPMN.md): Análisis del proceso de proveedores TIC ([`GESTION_PROVEEDORES_TIC_BPMN.md`](./docs/sge/GESTION_PROVEEDORES_TIC_BPMN.md)), modelo estándar [`proceso_proveedores_tic.bpmn`](./docs/sge/proceso_proveedores_tic.bpmn) y exportación [`proceso_proveedores_tic.svg`](./docs/sge/proceso_proveedores_tic.svg).
- 📄 [`docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md`](./docs/english/TECHNICAL_GLOSSARY_AND_EXECUTIVE_SUMMARY.md): Glosario técnico bilingüe (mínimo 30 términos) y *Executive Summary* para el cliente financiero.
- 📄 [`docs/ipe/`](./docs/ipe/Viabilidad_Forma_Juridica_Plan_y_Actas.md): Hoja de cálculo de presupuesto ([`Presupuesto_Viabilidad_VulnFollowUp.xlsx`](./docs/ipe/Presupuesto_Viabilidad_VulnFollowUp.xlsx)), forma jurídica/plan/actas ([`Viabilidad_Forma_Juridica_Plan_y_Actas.md`](./docs/ipe/Viabilidad_Forma_Juridica_Plan_y_Actas.md)) y plan de negocio/DAFO en PDF.
- 📄 [`docs/digitalizacion/BORRADOR_DIGITALIZACION_DORA.md`](./docs/digitalizacion/BORRADOR_DIGITALIZACION_DORA.md): Diagnóstico, tecnologías habilitadoras y flujo de datos DORA.
- 📄 [`docs/sostenibilidad/`](./docs/sostenibilidad/BORRADOR_SOSTENIBILIDAD_ODS.md): Borrador ODS ([`BORRADOR_SOSTENIBILIDAD_ODS.md`](./docs/sostenibilidad/BORRADOR_SOSTENIBILIDAD_ODS.md)), guion de exposición oral ([`GUION_EXPOSICION_ORAL_SOSTENIBILIDAD.md`](./docs/sostenibilidad/GUION_EXPOSICION_ORAL_SOSTENIBILIDAD.md)) y memorias PDF del módulo 1708.
- 📄 [`docs/MEMORIA_HITO_BLOQUE_DANI.md`](./docs/MEMORIA_HITO_BLOQUE_DANI.md) y [`docs/VulnFollowUp - Memoria Tecnica Hito Seguimiento (60-70%).pdf`](./docs/VulnFollowUp%20-%20Memoria%20Tecnica%20Hito%20Seguimiento%20%2860-70%25%29.pdf): Memorias de seguimiento técnico del hito intermodular.

---

## 🔄 4. Resumen Rápido: ¿Cómo viaja una petición completa de extremo a extremo?

Para tu defensa oral, este es el recorrido completo desde que el usuario pulsa un filtro en el navegador hasta que vuelve la respuesta desde MySQL:

```text
1. El usuario en React (VulnerabilitiesView.tsx) selecciona "CRÍTICA" + "API de pagos"
   (o hace clic en una barra del gráfico SVG en DashboardView.tsx).
                             │
                             ▼
2. api.ts envía la petición HTTPS con cabecera "Authorization: Bearer <JWT>"
   a https://localhost:8443/api/vulnerabilities (o vía proxy /api de vite.config.ts).
                             │
                             ▼
3. SecurityConfig + JwtAuthenticationFilter validan la firma del JWT,
   comprueban RBAC (ADMIN, ANALYST o VIEWER) y extraen el usuario autenticado.
                             │
                             ▼
4. VulnerabilityController empaqueta los parámetros en VulnerabilityFilter (inmutable)
   y llama a VulnerabilityService.searchSummaries(filter, pageable).
                             │
                             ▼
5. VulnerabilitySpecification (Criteria API) genera solo los JOIN y WHERE necesarios
   con parámetros preparados (?) y query.distinct(true) para evitar duplicados.
                             │
                             ▼
6. MySQL 8.4 (UTF-8mb4) ejecuta la consulta sobre los índices y devuelve las filas;
   VulnerabilityServiceImpl mapea a VulnerabilitySummaryDto dentro de @Transactional.
                             │
                             ▼
7. React renderiza la tabla con SeverityBadge (WCAG ▲ + lectura Tabla 2), StatusPill,
   activos afectados, responsable, fechas y permite abrir el detalle completo (CU4).
```

---

## ⚖️ 5. Matriz de Decisiones Técnicas: Por Qué Esta Opción y NO Otra

> Esta sección responde directamente a las preguntas del tribunal (*"¿Por qué usaste X en lugar de Y?"*, Bloque A y Bloque C).

| Área | Decisión elegida en VulnFollowUp | Alternativas descartadas | Por qué elegimos esta y no las otras |
|---|---|---|---|
| **Motor de Base de Datos** | **MySQL 8.4 (Docker)** en dev/prod + **H2 (`MODE=MySQL`)** en tests | PostgreSQL, MariaDB, SQLite o MongoDB (NoSQL) | El dominio tiene relaciones estrictas 1:N (`tic_providers → assets`), N:M (`vulnerability_assets`) y restricciones `CHECK` auditables: un modelo relacional 3FN es obligatorio frente a NoSQL. MySQL 8.4 con `mysql-connector-j` es estándar en 2.º DAM, y Docker evita conflictos locales con otros servicios (ej. XAMPP/MariaDB en puerto 3306). H2 en memoria ejecuta los 41+ tests en segundos sin necesitar servidor externo. |
| **Codificación SQL** | **`SET NAMES utf8mb4;`** en `schema.sql` y `data.sql` | Confiar en el charset por defecto del cliente CLI | Al inicializar Docker o ejecutar scripts desde Windows/PowerShell, el cliente `mysql` puede usar `latin1` y corromper tildes (`validaciÃ³n`). Fijar `SET NAMES utf8mb4;` garantiza acentos y `ñ` limpios desde el primer arranque. |
| **Acceso a Datos (AD)** | **Híbrido: Spring Data JPA + Criteria API + `JdbcTemplate` (`DashboardJdbcDao`)** | Solo JDBC manual para todo, o solo JPA sin SQL nativo | Usar solo JDBC obliga a escribir cientos de líneas de mapeo manual y gestión N:M; usar solo JPA ocultaría el conocimiento de SQL nativo. Combinar JPA (CRUD y relaciones), `Specification` (5 filtros dinámicos sin SQL Injection) y `JdbcTemplate` (agregaciones del dashboard) aprovecha lo mejor de ambos enfoques. |
| **Integridad ORM y Precisión** | **`ddl-auto=validate`**, **`open-in-view=false`**, **`CvssVersionConverter`** y **`BigDecimal`** | `ddl-auto=update`, OSIV activo o `float`/`double` | `validate` falla al arrancar si Java y `schema.sql` divergen; `open-in-view=false` impide consultas *N+1* ocultas en capa web; `AttributeConverter` permite mantener `3.1`/`4.0` exactos frente al `CHECK` de MySQL; `BigDecimal` evita errores de redondeo binario en notas CVSS (`9.8` vs `9.8000001`). |
| **Backend y Construcción** | **Spring Boot 3.3.4 (Java 21) + Maven Wrapper (`mvnw`)** | Node.js/Express, Python/Django o Maven instalado globalmente | Java + Spring Boot aporta tipado estático fuerte, `@Transactional` maduro, Spring Security integrado y ecosistema estándar en DAM. El wrapper `mvnw` evita que el evaluador tenga que instalar Maven. |
| **Seguridad y Sesiones** | **HTTPS/TLS (`PKCS12`) + BCrypt (coste 10) + JWT *stateless* + RBAC en servidor** | HTTP plano, MD5/SHA-256, sesiones con cookies (`JSESSIONID`) o validar roles solo en UI | HTTP expone contraseñas y CVEs; MD5/SHA-256 sin salt son vulnerables a tablas arcoíris; las sesiones en memoria no escalan y complican conectar Web + Android. JWT en cabecera `Authorization` funciona igual en React y Kotlin, y RBAC en `SecurityConfig` impide saltarse permisos con `curl`/Postman. |
| **Concurrencia (PSP)** | **`ExecutorService` fijo (4 hilos) + `ReentrantLock`** | `new Thread()` sin límite, `synchronized` en todo el servicio o `AtomicLong` independientes | Crear hilos sin tope agota la memoria; bloquear métodos enteros reduce concurrencia; `AtomicLong` independientes no garantizan que `totalImports` y `totalVulnerabilities` se actualicen juntos (*invariante compuesta*). `ReentrantLock` protege exactamente la sección crítica con `try/finally`. |
| **Arquitectura Frontend (DI)** | **React 19 + TypeScript estricto + Vite 6 + 7 componentes modulares** | JavaFX/Swing, Angular pesado, JS sin tipos o `App.tsx` monolítico | React + Vite ofrece arranque instantáneo y HMR en desarrollo, con menor curva y menor tamaño de bundle que Angular; TypeScript estricto (`tsc --noEmit`) detecta errores de contrato antes de ejecutar; dividir en 7 componentes desacopla vistas, modales y estado. |
| **Gráficos y Exportación (Sostenibilidad)** | **Gráficos SVG nativos + exportación CSV/HTML/JSON pura en cliente** | Librerías externas (Chart.js, Recharts, jsPDF) | Aplica directamente las buenas prácticas de *Sostenibilidad* (Módulo 1708): cero dependencias extra en el bundle (`~88 KB` gzip total en producción), menor transferencia de red, cero código muerto y sin vulnerabilidades de terceros. El HTML limpio es directamente imprimible a PDF desde el navegador. |
| **Proxy de desarrollo Vite** | **Proxy `/api` → `https://localhost:8443` en `vite.config.ts` (soporte URL o `/`)** | Desactivar SSL en el backend | Desactivar SSL comprometería la seguridad del backend; el proxy de desarrollo permite trabajar fluido usando `/` si el navegador bloquea el certificado autofirmado, manteniendo intacta la opción de URL HTTPS directa. |
| **Validación CVSS en Formulario** | **Aviso de coherencia en tiempo real no bloqueante en UI + bloqueo estricto en servidor** | Bloquear el botón enviar en el cliente sin llegar a la API | Si el botón se bloqueara en el navegador, en la defensa habría que usar `curl` aparte para enseñar el rechazo `400`. Así el usuario ve la advertencia WCAG y, si fuerza el envío, comprueba en directo el rechazo `400 Bad Request` del servidor (`CvssValidator`). |
| **Accesibilidad UI** | **WCAG 2.1 AA: Color + Icono (`▲ ◆ ● ✓`) + Lectura sencilla (Tabla 2)** | Solo etiquetas de color (rojo/verde) | Garantiza comprensión para usuarios con daltonismo (WCAG 1.4.1) y cumple el requisito explícito del enunciado de traducir la puntuación numérica a lenguaje claro para el cliente financiero. |
| **App Móvil (PMDM)** | **Kotlin + Jetpack Compose + `HttpsURLConnection` + `usesCleartextTraffic="false"`** | Java clásico con layouts XML o frameworks multiplataforma extra | Kotlin + Compose es el estándar moderno oficial de Android con menos código repetitivo y gestión reactiva de estado; usar `HttpsURLConnection` y `org.json` evita dependencias externas pesadas y reduce el tamaño del APK. |
| **Organización Documental** | **Repositorio modular por directorio + `i18n` ES/EN nativo** | Repositorios separados por módulo o librerías externas de i18n | Reúne backend, web, Android, BD y entregas de todos los módulos transversales bajo una única estructura reproducible (`12.3` del enunciado) y facilita la defensa única intermodular. |

---

## 🎓 6. Explicación desde Cero de los 6 Pilares Tecnológicos (Sin Conocimientos Previos)

> Esta sección explica cada tecnología y concepto del proyecto en lenguaje cotidiano, sin dar nada por sabido, conectando cada idea con los archivos reales del repositorio.

### 🛡️ 6.1. Ciberseguridad, Estándar CVSS (v3.1 / v4.0) y Marco Normativo DORA

#### La analogía: el taller de mantenimiento de un banco
Imagina un banco enorme que tiene cientos de puertas, cajas fuertes, cajeros y aplicaciones web. Cada día aparecen **grietas o fallos de seguridad** en programas que usa el banco (una cerradura defectuosa, una ventana mal cerrada). A cada uno de esos fallos de software se le llama **vulnerabilidad**.

- **CVE (*Common Vulnerabilities and Exposures*):** es como el **DNI internacional** de un fallo famoso. En vez de decir *"ese fallo grave que salió en 2021 en el programa Log4j"*, todo el mundo lo llama **`CVE-2021-44228`**. Cuando el fallo es propio de nuestra empresa y no está en internet, le ponemos nuestro código interno (por ejemplo `VFU-2026-001`).
- **CVSS (v3.1 y v4.0):** imagina que tienes 200 grietas en el edificio y solo 2 técnicos. ¿Cuál arreglas primero? **CVSS** es el **termómetro oficial** (de `0.0` a `10.0`) que mide lo grave que es un fallo:
  - `0.0` → **NINGUNA** (*No supone riesgo técnico*).
  - `0.1 a 3.9` → **BAJA** (*Riesgo limitado; se planifica su corrección*).
  - `4.0 a 6.9` → **MEDIA** (*Debe corregirse en un plazo razonable*).
  - `7.0 a 8.9` → **ALTA** (*Requiere atención prioritaria*).
  - `9.0 a 10.0` → **CRÍTICA** (*Requiere actuación inmediata*).
  - Además de la nota, CVSS incluye una **fórmula de letras llamada vector** (por ejemplo `CVSS:3.1/AV:N/AC:L/...`) que resume en una línea cómo se ataca el fallo (*¿desde internet?, ¿hace falta contraseña?, ¿roba datos?*). Nuestra aplicación entiende y valida las versiones **3.1** y **4.0** mediante [`CvssValidator`](./backend/src/main/java/es/nebrija/vulnfollowup/service/validation/CvssValidator.java).
- **DORA (Reglamento Europeo 2022/2554):** es una **ley de la Unión Europea** para bancos y empresas financieras. Les exige poder **demostrarle a un inspector** cuándo encontraron cada fallo, quién lo arregló, qué evidencia dejó escrita y qué empresas externas (**proveedores TIC**, como tu proveedor de nube) están en riesgo por contratos caducados o fallos críticos sin resolver.
- **Ciclo de remediación:** `ABIERTA` → `PENDIENTE_REMEDIACION` → `RESUELTA` → `CERRADA`.

> **En una frase:** *VulnFollowUp es el cuaderno de control inteligente que ayuda a un banco a saber qué fallos tiene, cuáles son más graves (CVSS), qué proveedores externos se ven afectados y dejar pruebas auditables de todo para cumplir la ley europea DORA.*

---

### 🗄️ 6.2. Acceso a Datos, SQL, JPA / Hibernate y JDBC

#### La analogía: el almacén y los traductores
Cuando cierras un programa en Java, la memoria RAM se borra. Por eso guardamos todo en **MySQL 8.4** dentro de tablas (`users`, `assets`, `vulnerabilities`, `tic_providers`, etc., definidas en [`database/schema.sql`](./database/schema.sql)).

- **Normalización (3FN) y relaciones:** en vez de repetir el contrato de `HostingSur S.L.` en cada servidor, lo guardamos **una sola vez** en `tic_providers` y los servidores apuntan a él por clave foránea (**FK**). Cuando un fallo afecta a varios activos y viceversa (**N:M**), usamos la tabla puente `vulnerability_assets`.
- **JDBC (`JdbcTemplate`):** habla **SQL nativo** directo con la BD. Ideal para las métricas agregadas en [`DashboardJdbcDao`](./backend/src/main/java/es/nebrija/vulnfollowup/repository/jdbc/DashboardJdbcDao.java).
- **JPA / Hibernate (ORM):** traduce automáticamente clases Java (`@Entity`) a tablas SQL.
  - **Criteria API (`VulnerabilitySpecification`):** combina hasta 5 filtros opcionales de forma segura y parametrizada contra **inyección SQL**.
  - **Transacciones (`@Transactional` y *Rollback*):** en [`VulnerabilityImportService`](./backend/src/main/java/es/nebrija/vulnfollowup/service/importer/VulnerabilityImportService.java), si al importar 20 vulnerabilidades falla una, el *rollback* deshace toda la carga para no dejar la BD a medias.

---

### 🌐 6.3. API REST, DTOs y Códigos HTTP

Nuestro **Backend** (Spring Boot en `https://localhost:8443`) es la **cocina**. La **Web SPA** (`desktop-client/`) y la **App Android** (`android-app/`) son las **mesas**. Ningún cliente accede a la base de datos: hablan con la API en **JSON** usando verbos HTTP (`GET` leer, `POST` crear, `PUT` actualizar entero, `PATCH` cambiar estado con evidencia) y bandejas seguras (**DTOs**) que nunca filtran `passwordHash`. Ante cualquier fallo, [`GlobalExceptionHandler`](./backend/src/main/java/es/nebrija/vulnfollowup/web/advice/GlobalExceptionHandler.java) devuelve `400`, `401`, `403`, `404` o `409`.

---

### 🔐 6.4. Seguridad, HTTPS/SSL, BCrypt, JWT, RBAC y CORS

1. **HTTPS / TLS (`.p12`):** cifra toda la comunicación en tránsito (puerto `8443` en backend y `usesCleartextTraffic="false"` en Android).
2. **BCrypt:** almacena hashes irreversibles con *salt*, nunca contraseñas en texto claro.
3. **JWT (*stateless*):** al hacer login (`POST /api/auth/login`), [`JwtService`](./backend/src/main/java/es/nebrija/vulnfollowup/security/JwtService.java) firma un pase de 1 hora (`HMAC-SHA`) que los clientes envían en `Authorization: Bearer <token>`.
4. **RBAC en servidor:** [`SecurityConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/security/SecurityConfig.java) comprueba siempre el rol (`VIEWER` solo lectura, `ANALYST` operativa y remediación, `ADMIN` además proveedores TIC).
5. **CORS:** autoriza solo orígenes conocidos (`http://localhost:5173`, etc.).

---

### ⚡ 6.5. Concurrencia — PSP (`ExecutorService`, Condición de carrera y `ReentrantLock`)

1. **`ExecutorService` (4 hilos):** [`ConcurrencyConfig`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyConfig.java) delega importaciones e informes pesados a trabajadores en segundo plano (`202 Accepted` + `jobId`) sin bloquear el servidor web.
2. **Condición de carrera y `ReentrantLock`:** si dos hilos incrementan un contador a la vez sin sincronización, se pierden actualizaciones. [`ConcurrentMetricsRegistry`](./backend/src/main/java/es/nebrija/vulnfollowup/concurrency/ConcurrentMetricsRegistry.java) protege las métricas compartidas con un `ReentrantLock` liberado siempre en `finally`, demostrado en [`ConcurrencyRaceConditionTest`](./backend/src/test/java/es/nebrija/vulnfollowup/concurrency/ConcurrencyRaceConditionTest.java).

---

### 🧪 6.6. Pruebas Automatizadas (Backend, Web, Android y Postman)

Cada capa cuenta con su propia batería reproducible sin tocar datos reales de producción:
1. **Backend (`.\mvnw.cmd test`):** unitarios (Mockito/JUnit 5), `@DataJpaTest` con H2 en memoria (`SchemaValidationTest`, `VulnerabilityRepositoryTest`), integración HTTP `MockMvc` (`ApiSecurityAndEndpointsIntegrationTest`, `AsyncJobsIntegrationTest`, `TicProviderControllerTest`) y prueba de concurrencia.
2. **Frontend (`npm test` + `npm run build`):** validación nativa con `node --test` en [`api.test.mjs`](./desktop-client/src/api.test.mjs) y compilación estricta TypeScript + Vite.
3. **Android (`ApiClientTest.kt`):** pruebas unitarias en JVM del cliente HTTP y mapeo JSON.
4. **Postman (`backend/tests/`):** colección automatizada lista para demostrar en vivo contra `https://localhost:8443`.

---

## 📚 7. Glosario Extendido de VulnFollowUp

### 7.1. Git, Maven y Entorno de Proyecto
- **`.gitkeep`**: archivo vacío convencional para que Git versione directorios inicialmente vacíos.
- **`.gitignore`**: excluye de Git compilados (`target/`, `dist/`), dependencias (`node_modules/`), archivos de IDE y secretos (`.env`, `*.p12`, `*.key`).
- **`.env` / `.env.example`**: patrón de variables externalizadas; `.env` guarda ajustes locales (ignorado por Git) y `.env.example` es la plantilla versionada sin secretos.
- **Conventional Commits**: estándar de mensajes (`feat(...)`, `fix(...)`, `docs(...)`) para trazabilidad limpia del historial.
- **`git rebase`**: reaplica commits locales encima de nuevos commits remotos (`origin/main`) manteniendo un historial lineal.
- **Maven (`pom.xml`) y Maven Wrapper (`mvnw` / `mvnw.cmd`)**: gestor de compilación Java con versión fijada en wrapper para no depender de instalación previa.

### 7.2. Bases de Datos Relacionales y SQL
- **DDL / DML**: definición de estructura (`CREATE TABLE`, `CHECK`, `FOREIGN KEY`) frente a manipulación de datos (`SELECT`, `INSERT IGNORE`, `UPDATE`).
- **3FN (Tercera Forma Normal)**: cada atributo depende solo de la clave primaria, evitando duplicidad (ej. separar `tic_providers` de `assets`).
- **Políticas `ON DELETE`**: `RESTRICT` (impide borrar padre con hijos), `CASCADE` (borra dependientes) y `SET NULL` (desvincula sin borrar historial).
- **Idempotencia**: ejecutar una operación varias veces produce el mismo resultado sin duplicados (`CREATE TABLE IF NOT EXISTS`, `INSERT IGNORE INTO`, importador JSON).
- **HikariCP y H2 (`MODE=MySQL`)**: pool JDBC de alto rendimiento en producción y BD en memoria RAM para tests.

### 7.3. Java, Spring Boot, JPA / Hibernate y Acceso a Datos
- **ORM / JPA / Hibernate**: mapeo objeto-tabla (`@Entity`, `@Table`, `@ManyToMany`).
- **`AttributeConverter` (`@Converter(autoApply = true)`)**: traduce entre `CvssVersion.V3_1` y `"3.1"` en SQL.
- **`open-in-view=false` (OSIV)** y **`FetchType.LAZY`**: evitan consultas *N+1* ocultas y obligan a mapear DTOs dentro de `@Transactional`.
- **Criteria API (`Specification`) y `JdbcTemplate`**: consultas dinámicas seguras contra SQL Injection frente a SQL nativo rápido para métricas.
- **`@Transactional` (`rollbackFor = Exception.class`)**: garantiza atomicidad (todo o nada).
- **`record` y `BigDecimal`**: DTOs inmutables y precisión decimal exacta para puntuaciones CVSS.

### 7.4. Seguridad, HTTPS/SSL, JWT y RBAC
- **HTTPS / TLS / `PKCS12` (`.p12`) / SAN**: cifrado en tránsito con certificado local validado para `localhost` y `127.0.0.1`.
- **BCrypt**: hash unidireccional lento con *salt* aleatorio para contraseñas.
- **JWT (*JSON Web Token*)**: token firmado (`header.payload.signature`) con `HMAC-SHA` para autenticación *stateless*.
- **RBAC, CORS, CSRF y Mass Assignment**: autorización por rol en servidor, control de orígenes del navegador, desactivación segura de CSRF sin cookies y protección mediante DTOs.

### 7.5. API REST, DTOs y Códigos HTTP
- **DTO + Bean Validation (`@Valid`) + `@RestControllerAdvice`**: contratos HTTP desacoplados con validación automática y respuestas de error homogéneas (`200`, `201`, `202`, `400`, `401`, `403`, `404`, `409`).

### 7.6. Concurrencia (PSP) y Pruebas Automatizadas
- **`ExecutorService` / `ReentrantLock` / Invariante compuesta / `ConcurrentHashMap` / `CountDownLatch`**: pool de hilos reutilizable, exclusión mutua segura y herramientas para demostrar condiciones de carrera en tests.

### 7.7. Ciberseguridad, Estándar CVSS y Marco Normativo DORA
- **CVE, CVSS Base (v3.1 / v4.0), DORA (UE 2022/2554) y Ciclo de remediación**: vocabulario estándar de vulnerabilidades, severidad técnica y gobernanza de proveedores TIC.

### 7.8. Frontend SPA, Móvil Android, Accesibilidad y Codificación
- **SPA (*Single Page Application*)**: aplicación web que carga una única página (`index.html`) y actualiza vistas dinámicamente vía JSON sin recargar el navegador.
- **Vite y HMR (*Hot Module Replacement*)**: empaquetador moderno que compila TypeScript/React al instante y refleja cambios en vivo en el navegador sin perder el estado.
- **Proxy inverso de desarrollo (`/api` en `vite.config.ts`)**: redirige llamadas del mismo origen (`http://localhost:5173/api/...`) hacia el backend (`https://localhost:8443/api/...`), evitando problemas de certificado autofirmado o CORS en desarrollo.
- **TypeScript (`strict: true`, `tsc --noEmit`)**: superconjunto tipado de JavaScript que verifica contratos de datos en tiempo de compilación antes de generar el bundle.
- **i18n (*Internationalization*)**: separación de textos en un diccionario (`i18n.ts`) para alternar dinámicamente entre español e inglés.
- **WCAG 2.1 AA**: estándar de accesibilidad web (contraste ≥ 4.5:1, foco visible por teclado, atributos `aria-*`/`role="dialog"` y no depender solo del color gracias a iconos `▲ ◆ ● ✓`).
- **SVG accesible**: gráficos vectoriales nativos ligeros sin librerías externas que escalan con nitidez y reducen el peso de la aplicación (*Software Sostenible*).
- **UTF-8 (`utf8mb4`) y *Mojibake***: `utf8mb4` es la codificación estándar completa de Unicode en MySQL; el *mojibake* (`validaciÃ³n`) aparece cuando texto UTF-8 se interpreta erróneamente como `latin1`, y se previene con `SET NAMES utf8mb4;`.
- **Jetpack Compose (Material 3)**: toolkit declarativo moderno de Android en Kotlin donde la interfaz se describe como funciones `@Composable` reactivas.
- **BPMN (*Business Process Model and Notation*)**: estándar visual (`.bpmn` / `.svg`) usado en SGE para modelar el flujo de alta, criticidad y revisión de proveedores TIC.

---
*Documento actualizado para todo el repositorio oficial **VulnFollowUp** (Proyecto Intermodular 2.º DAM).*
