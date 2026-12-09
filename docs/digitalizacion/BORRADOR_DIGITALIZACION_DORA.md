# Borrador Estructurado de Digitalización Aplicada — VulnFollowUp (Marco DORA)

- **Proyecto Intermodular · 2.º DAM (Hito de Seguimiento 60–70 %)**
- **Módulo:** Digitalización Aplicada a los Sectores Productivos

---

## 1. Diagnóstico de Madurez Digital del Sector Objetivo (Pymes Proveedoras TIC)

Las pymes tecnológicas que prestan servicios a entidades financieras europeas presentan una brecha operativa ante el **Reglamento (UE) 2022/2554 (DORA)**:
- **Situación de partida (*As-Is*):** seguimiento manual de vulnerabilidades en hojas de cálculo aisladas, sin validación formal de vectores CVSS, sin control de caducidad de contratos de subcontratistas TIC ni rastro inmutable de quién aprobó cada mitigación.
- **Situación digitalizada (*To-Be* con VulnFollowUp):** repositorio relacional único en 3FN (`MySQL`), API REST cifrada (`HTTPS/TLS`) con autenticación `JWT` y roles (`ADMIN`, `ANALYST`, `VIEWER`), cálculo automático del estado `"EN_RIESGO"` de proveedores TIC y acceso ubicuo desde escritorio (`React SPA`) y movilidad (`Android Kotlin`).

---

## 2. Mapa de Tecnologías Habilitadoras Digitales (THD)

| Área THD | Implementación en VulnFollowUp | Valor Operativo DORA |
| :--- | :--- | :--- |
| **Ciberseguridad y Confianza Digital** | TLS 1.2/1.3 (`PKCS12`), hashes `BCrypt` (coste 10), tokens `JWT` HMAC-SHA256, control `RBAC` en servidor y `audit_logs`. | Garantiza confidencialidad, integridad y no repudio en auditorías financieras. |
| **Arquitectura API-First & Cloud** | Backend stateless Spring Boot 3.3.4 desacoplado de clientes SPA y Android, preparado para despliegue reproducible con contenedores. | Escalabilidad horizontal y única fuente de verdad sin duplicidad de lógica. |
| **Automatización y Concurrencia** | Importación masiva transaccional con rollback atómico (`@Transactional`), `ExecutorService` asíncrono y `ReentrantLock`. | Elimina errores humanos de carga manual y bloqueos de interfaz en lotes pesados. |
| **Analítica Operativa en Tiempo Real** | `DashboardJdbcDao` (`JdbcTemplate`) y regla automática DORA sobre `tic_providers` + `cvss_assessments`. | Detección inmediata de contratos vencidos y proveedores críticos expuestos. |

---

## 3. Flujo de Datos Extremo a Extremo y Gobernanza Ética

```mermaid
flowchart LR
    A["Fuentes Sintéticas / CVEs Públicos<br/>(data/vulnerabilities.json)"] -->|"HTTPS POST /import"| B["Spring Boot API<br/>(JwtFilter + RBAC)"]
    C["Clientes Web SPA & Android"] -->|"HTTPS / TLS (Puerto 8443)"| B
    B --> D["CvssValidator &<br/>Regla DORA EN_RIESGO"]
    D -->|"Transacción ACID / Rollback"| E[("MySQL 8 (3FN)<br/>8 tablas normalizadas")]
    E -->|"JdbcTemplate / JPA"| F["Dashboard, Informes /report<br/>y Trazabilidad audit_logs"]
```

- **Ética, privacidad y seguridad desde el diseño:** la plataforma opera de forma **exclusivamente defensiva**; no ejecuta escaneos activos sobre redes externas, externaliza todas las credenciales mediante variables de entorno (`.env.example`) y emplea únicamente CVEs públicos y datos sintéticos libres de información personal real (cumplimiento RGPD).
