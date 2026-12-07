# Proceso de Gestión de Proveedores TIC (BPMN · Marco DORA / SGE)

- **Issue / Tarea:** `#11` (`09. Módulo Proveedores TIC (SGE/DORA): Endpoints API, Regla de Negocio y BPMN`)
- **Módulo implicado:** Sistemas de Gestión Empresarial (SGE) y Programación de Servicios y Procesos (PSP)
- **Normativa de referencia:** Reglamento (UE) 2022/2554 (**DORA** — Gestión del riesgo de terceros TIC)
- **Artefactos incluidos en `docs/sge/`:**
  - Modelo estándar BPMN 2.0 XML: [proceso_proveedores_tic.bpmn](./proceso_proveedores_tic.bpmn)
  - Diagrama visual vectorial: [proceso_proveedores_tic.svg](./proceso_proveedores_tic.svg)

---

## 1. Vista Visual del Proceso BPMN

![Diagrama BPMN de Gestión de Proveedores TIC](./proceso_proveedores_tic.svg)

```mermaid
flowchart LR
    A(["Inicio: Necesidad de proveedor TIC"]) --> B["1. Alta Proveedor TIC<br/>POST /api/providers (Solo ADMIN)"]
    B --> C["2. Evaluar Criticidad DORA<br/>BAJA / MEDIA / ALTA / CRITICA"]
    C --> D["3. Registrar Contrato y Activos<br/>contract_ref, contract_review_date, assets.provider_id"]
    D --> E(("Revisión periódica /<br/>consulta API"))
    E --> F["4. Evaluar Regla DORA<br/>contract_review_date vencida O<br/>CRITICA con CVE CRITICA abierta"]
    F --> G{"¿En riesgo?"}
    G -- "No" --> H["Estado CONFORME"]
    H --> I(["Fin: Seguimiento periódico"])
    G -- "Sí" --> J["5. Marcar EN_RIESGO + Informe<br/>GET /api/providers/{id}/report"]
    J --> K["6. Analista prioriza CVEs pendientes<br/>(severidad y fecha objetivo · CU4)"]
    K --> L["7. ADMIN renueva contrato / datos<br/>PUT /api/providers/{id}"]
    L --> M(["Fin: Riesgo mitigado"])
```

---

## 2. Participantes (Carriles / Swimlanes) y Control RBAC

| Carril (Rol) | Responsabilidades en el proceso | Permisos API REST |
| :--- | :--- | :--- |
| **Administrador (`ADMIN`)** | Alta y actualización de proveedores TIC, asignación de criticidad contractual (`BAJA`–`CRITICA`), registro de fechas de revisión y renovación de contratos. | `POST /api/providers`, `PUT /api/providers/{id}`, `GET /api/providers`, `GET /api/providers/{id}/report` |
| **Plataforma VulnFollowUp (Motor DORA)** | Evaluar automáticamente el estado de cumplimiento (`CONFORME` vs `EN_RIESGO`) combinando fecha de revisión contractual y vulnerabilidades activas en los activos del proveedor. | Cálculo automático en `TicProviderService` |
| **Analista de Seguridad (`ANALYST`)** | Consultar el cuadro de proveedores e informes de vulnerabilidades pendientes por proveedor, y ejecutar el flujo de remediación (**CU4**) sobre los activos afectados. | `GET /api/providers`, `GET /api/providers/{id}/report` *(403 en `POST`/`PUT`)* |
| **Auditor / Invitado (`VIEWER`)** | Consulta de solo lectura de proveedores e informes de cumplimiento sin capacidad de modificación. | `GET /api/providers`, `GET /api/providers/{id}/report` *(403 en `POST`/`PUT`)* |

---

## 3. Fases del Ciclo de Vida del Proveedor TIC

1. **Alta del Proveedor (`POST /api/providers`):**
   - Solo un usuario con rol `ADMIN` puede dar de alta un proveedor en `tic_providers` (`name` único, `service_provided`, `criticality`, `contract_ref`, `contract_start_date`, `contract_review_date` obligatoria y datos de contacto).
2. **Evaluación de Criticidad DORA:**
   - Se clasifica al proveedor según el impacto operativo de los activos tecnológicos que soporta (`BAJA`, `MEDIA`, `ALTA`, `CRITICA`). Por ejemplo, `CloudShield Iberia S.L.` soporta `API de pagos` en `PRODUCCION` y tiene criticidad `CRITICA`.
3. **Formalización Contractual y Vinculación con Activos:**
   - Se registra la referencia contractual (`contract_ref`) y la próxima fecha límite de revisión (`contract_review_date`), vinculando cada activo en `assets.provider_id` con integridad referencial `ON DELETE RESTRICT`.
4. **Revisión Periódica y Regla de Negocio DORA (`"EN_RIESGO"`):**
   - Cada consulta de listado (`GET /api/providers`) o informe (`GET /api/providers/{id}/report`) evalúa la regla DORA:
     - Se marca el proveedor como **`"EN_RIESGO"`** si tiene **`contract_review_date < fecha_actual`** (revisión contractual vencida), **O** si tiene **`criticality == CRITICA`** y alguno de sus activos asociados tiene una vulnerabilidad pendiente (`ABIERTA` o `PENDIENTE_REMEDIACION`) con valoración CVSS **`CRITICA`**.
     - En caso contrario, su estado DORA es **`"CONFORME"`**.
5. **Informe de Cumplimiento y Mitigación (`GET /api/providers/{id}/report`):**
   - Devuelve el resumen del proveedor, el motivo exacto de riesgo (si aplica) y el listado de vulnerabilidades pendientes (`ABIERTA` / `PENDIENTE_REMEDIACION`) en sus activos, indicando severidad CVSS, puntuación Base y `target_resolution_date`.
   - El equipo técnico (`ANALYST`) remedia las vulnerabilidades críticas y el `ADMIN` actualiza la fecha de revisión contractual mediante `PUT /api/providers/{id}`.
