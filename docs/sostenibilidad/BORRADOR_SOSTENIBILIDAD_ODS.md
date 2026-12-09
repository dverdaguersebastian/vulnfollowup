# Borrador Estructurado de Sostenibilidad Aplicada — VulnFollowUp (ODS y Green Software)

- **Proyecto Intermodular · 2.º DAM (Hito de Seguimiento 60–70 %)**
- **Módulo:** Sostenibilidad Aplicada al Sistema Productivo

---

## 1. Alineación con los Objetivos de Desarrollo Sostenible (Agenda 2030)

| ODS | Meta Asociada | Contribución Directa de VulnFollowUp |
| :---: | :--- | :--- |
| **ODS 8** | Trabajo decente y crecimiento económico | Facilita que pymes tecnológicas locales homologuen su seguridad ante banca/fintechs sin costes prohibitivos de licencias GRC. |
| **ODS 9** | Industria, innovación e infraestructura | Refuerza la resiliencia digital de infraestructuras críticas financieras y de sus proveedores TIC bajo el marco europeo DORA. |
| **ODS 12** | Producción y consumo responsables | Aplica principios de *Green Software* (paginación, consultas agregadas SQL y contención de recursos) reduciendo transferencia y cómputo innecesario. |
| **ODS 16** | Paz, justicia e instituciones sólidas | Promueve transparencia, trazabilidad inmutable (`audit_logs` y `remediation_comments`) y prevención del fraude/ciberdelito. |

---

## 2. Prácticas de Eficiencia Energética y *Green Software* Implementadas

1. **Paginación en servidor (`Page<VulnerabilitySummaryDto>`):** `GET /api/vulnerabilities` devuelve páginas acotadas (`size = 20` por defecto) y proyecciones ligeras en lugar de serializar historiales completos, reduciendo ancho de banda y consumo de batería en clientes móviles.
2. **Consultas analíticas agregadas con `JdbcTemplate` (`DashboardJdbcDao`):** el cálculo de KPIs (`COUNT`, `AVG(base_score)`, agrupaciones por estado y severidad) se resuelve directamente en el motor SQL sin hidratar entidades Hibernate en memoria RAM.
3. **Desactivación de *Open-Session-In-View* y carga `FetchType.LAZY`:** evita ráfagas de consultas *N+1* accidentales contra la base de datos.
4. **Concurrencia acotada (`Executors.newFixedThreadPool(4)` y HikariCP `max=10`):** impide picos descontrolados de hilos y conexiones que saturen CPU/memoria ante cargas concurrentes.

---

## 3. Plan de Medición Comparativa para la Fase Final (Fase 3 / Fase 4)

| Indicador Ambiental / Técnico | Escenario Base (Sin optimizar) | Escenario Optimizado (VulnFollowUp) | Estado en Hito 11/12 |
| :--- | :--- | :--- | :---: |
| Tamaño de respuesta HTTP en listado | Catálogo completo sin paginar + grafos anidados | Página `size=20` con `VulnerabilitySummaryDto` | **Implementado (`#10`)** |
| Consultas SQL para resumen Dashboard | Hidratación JPA en memoria de todas las filas | 4 consultas SQL agregadas vía `DashboardJdbcDao` | **Implementado (`#10`)** |
| Peticiones de red repetidas en móvil | Recarga continua en cada apertura de vista | Caché local `Room` / `DataStore` en Android | Planificado Fase 3 (`#22`) |
