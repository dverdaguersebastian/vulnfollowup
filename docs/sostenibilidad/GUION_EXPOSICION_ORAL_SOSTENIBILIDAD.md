# 🎤 Guion de Exposición Oral — La Sostenibilidad en VulnFollowUp

**Módulo 1708 · Sostenibilidad aplicada al sistema productivo · 2.º DAM (Curso 2026-2027)**  
**Equipo:** Diego Verdaguer Sebastián (`dverdaguersebastian`) y Dani Daroca (`danidaroca`)  
**Duración máxima reglamentaria:** **5 minutos** *(objetivo del guion: ~4 min 40 seg para dejar 20 s de margen)*.  
**Criterios evaluados (30 puntos):** Comprensión y dominio sin leer (10 pts), Justificación de propuestas (10 pts), Comunicación y participación equilibrada (10 pts).

> **Consejo clave:** No leáis diapositivas ni la memoria. Hablad señalando los puntos reales del código y de la arquitectura de **VulnFollowUp** (tablas SQL, JPA, clientes y datos JSON).

---

## ⏱️ Distribución Cronometrada de Turnos

| Tramo | Tiempo | Quién interviene | Contenido a exponer |
| :---: | :---: | :--- | :--- |
| **1** | `0:00 – 0:30` *(30 s)* | **Diego** | Introducción breve: qué problema resuelve VulnFollowUp (DORA para pymes TIC) y por qué la sostenibilidad afecta al código. |
| **2** | `0:30 – 1:40` *(1 min 10 s)* | **Dani** | Los **3 impactos clave** detectados (2 ambientales + 1 social) y a quién afectan. |
| **3** | `1:40 – 3:35` *(1 min 55 s)* | **Diego + Dani** | Las **3 medidas de mejora y economía circular** (Medida 1 Diego; Medidas 2 y 3 Dani). |
| **4** | `3:35 – 4:25` *(50 s)* | **Diego** | La **decisión concreta** que incorporamos al proyecto tras este análisis y su justificación. |
| **5** | `4:25 – 4:45` *(20 s)* | **Dani** | Cierre breve conectando sostenibilidad, cumplimiento DORA y viabilidad en pymes. |

---

## 🗣️ Guion por Intervenciones (Para interiorizar, NO para leer literal)

### 1. Introducción — Diego (`0:00 – 0:30`)
* **Idea fuerza:** «Buenos días. Somos Diego y Dani, y nuestro proyecto es **VulnFollowUp**, una plataforma Micro-SaaS para que las pymes tecnológicas gestionen vulnerabilidades CVSS y proveedores TIC cumpliendo el Reglamento europeo **DORA**.»
* **Conexión:** «Al analizar la sostenibilidad de nuestra plataforma vimos que no basta con ahorrar papel: nuestras decisiones en Java, en MySQL y en la interfaz determinan cuánta energía consume el servidor, si obligamos a los clientes a tirar ordenadores antiguos y si excluimos o exponemos a personas.»

---

### 2. Principales Impactos Detectados — Dani (`0:30 – 1:40`)
* **Idea fuerza:** «Hemos identificado **tres impactos críticos** en el ciclo de vida de VulnFollowUp:»
  1. **Primer impacto (Ambiental — Uso y Mantenimiento):** «El crecimiento sin límite de las tablas históricas como `audit_logs` y `remediation_comments`, junto con consultas pesadas que cruzan vulnerabilidades, activos (`N:M`) y métricas CVSS (`1:N`). Si no se controlan, disparan la CPU, los backups diarios en proveedores como *FinData Backup* y el consumo eléctrico del centro de datos.»
  2. **Segundo impacto (Ambiental — Diseño y Uso):** «La **obsolescencia de hardware en los clientes**. Si entregamos un cliente de escritorio pesado tipo Electron (que duplica Chromium y consume cientos de megas de RAM) o una app Android sin caché que pide los 20 CVEs por 4G cada vez, los portátiles modestos se quedan obsoletos antes y generamos residuos electrónicos (RAEE).»
  3. **Tercer impacto (Social — Desarrollo, Despliegue y Uso):** «La **privacidad y la accesibilidad**. Guardamos IPs en `audit_logs`, responsables en `assets` y vulnerabilidades críticas abiertas como `CVE-2024-3094`. Una fuga dañaría a clientes y bancos; y un dashboard basado solo en colores rojo/verde excluiría a analistas con daltonismo.»

---

### 3. Las Tres Medidas de Mejora y Economía Circular — Diego y Dani (`1:40 – 3:35`)

#### Medida 1 — Diego (`1:40 – 2:20`)
* **Título:** *Ciclo de vida, compresión y paginación estricta (Economía Circular de recursos).*
* **Qué explicas:** «En la capa de servidor y base de datos, el problema es el crecimiento infinito de logs y listados. El cambio consiste en añadir una tarea `@Scheduled` en Spring Boot que archive eventos de `audit_logs` mayores de 12 meses en JSON comprimido con GZIP (reduciendo más de un 80 % el volumen activo) y exigir paginación `Pageable` en todas las búsquedas dinámicas de `VulnerabilityRepository`. Así reducimos espacio en disco, backups y energía manteniendo la trazabilidad que pide DORA.»

#### Medida 2 — Dani (`2:20 – 3:00`)
* **Título:** *SPA ligera en Nginx + caché offline en Android (Economía Circular: alargar vida útil).*
* **Qué explicas:** «Para evitar la obsolescencia del hardware, descartamos Electron y servimos el cliente de escritorio como una aplicación web SPA ligera en un contenedor Nginx, junto con caché local `Room` y cabeceras `ETag / 304 Not Modified` en la app Android. El beneficio es doble: cualquier pyme puede usar VulnFollowUp en portátiles antiguos con 4 GB de RAM alargando su vida útil, y en móvil reducimos tráfico de red y consumo de batería.»

#### Medida 3 — Dani (`3:00 – 3:35`)
* **Título:** *Accesibilidad WCAG 2.1 AA y modo oscuro (Sostenibilidad Social y eficiencia).*
* **Qué explicas:** «En diseño de interfaz, añadimos etiquetas textuales e iconos junto al color en cada severidad CVSS (por ejemplo `[CRÍTICA · 10.0]`), contraste mínimo 4,5:1, navegación por teclado y modo oscuro opcional —que además ahorra energía en pantallas OLED—, validándolo con Lighthouse. Así garantizamos inclusión real para cualquier analista o auditor.»

---

### 4. Decisión Concreta Incorporada al Proyecto — Diego (`3:35 – 4:25`)
* **Pregunta clave del enunciado:** *¿Qué decisión concreta incorporáis al proyecto después de este análisis?*
* **Tu respuesta directa:** «Tras este análisis, hemos decidido incorporar un diseño **"Sostenible por Defecto"** en la siguiente iteración del backend y cliente mediante dos cambios concretos:
  1. **Cerrar definitivamente la puerta a Electron** y mantener la arquitectura **SPA en Nginx + contenedor JRE slim**, evitando duplicar navegadores pesados en los equipos de las pymes.
  2. **Eliminar el retorno sin paginar como vía principal en la futura API REST** —aunque `VulnerabilityRepository` tiene ahora una sobrecarga `findByFilter` sin paginar para pruebas internas, en los endpoints REST solo expondremos la versión paginada con `Pageable`— e incluir el archivado comprimido de `audit_logs`.
  Esto demuestra que la sostenibilidad no es un adorno: nos hace más baratos de operar, más rápidos y más alineados con DORA.»

---

### 5. Cierre — Dani (`4:25 – 4:45`)
* **Idea fuerza:** «En resumen, VulnFollowUp une cumplimiento normativo DORA, seguridad por diseño con Criteria API y BCrypt, y eficiencia ambiental y social para pymes. Muchas gracias, quedamos a vuestra disposición para cualquier pregunta.»

---

## 🛡️ Batería de Posibles Preguntas del Tribunal (y Respuestas Cortas)

1. **«¿Por qué decís que usar JPA con `FetchType.LAZY` y `CriteriaBuilder` mejora la sostenibilidad?»**
   * *Respuesta (Diego):* Porque `LAZY` evita cargar en RAM todas las tablas relacionadas (`assets`, `cvss_assessments`, `remediation_comments`) cuando solo queremos listar títulos o filtrar. Menos memoria y menos I/O en MySQL significan menos ciclos de CPU y menos electricidad en el servidor, además de evitar inyecciones SQL gracias a los parámetros `?` de `VulnerabilitySpecification`.

2. **«¿No entra en conflicto purgar o archivar `audit_logs` con las auditorías del Reglamento DORA?»**
   * *Respuesta (Diego):* No, porque no destruimos evidencia antes de plazo: movemos los logs antiguos (>12 meses) de la base de datos caliente MySQL a ficheros históricos comprimidos en frío (GZIP/Zstd) con integridad verificable. Así mantenemos la trazabilidad legal sin sobrecargar los índices ni las copias diarias.

3. **«¿Dónde está exactamente la Economía Circular en un producto puramente software?»**
   * *Respuesta (Dani):* Principalmente en dos frentes: primero, **frenar la obsolescencia inducida por el software**, haciendo que nuestra app funcione fluida en PCs de 6–8 años con 4 GB de RAM gracias a servir una SPA ligera en Nginx en vez de Electron; segundo, **reducir y reutilizar recursos** de almacenamiento y red mediante compresión de logs y caché `ETag`/`Room` en Android.

4. **«¿Cómo protegéis la privacidad (RGPD) si almacenáis IPs, nombres de responsables y usuarios?»**
   * *Respuesta (Diego):* Aplicamos minimización de datos: en preproducción usamos bases anonimizadas (`actives.json`), en producción las contraseñas van hasheadas con BCrypt, las claves se externalizan en variables de entorno (`.env`) fuera de Git, los `toString()` no imprimen secretos y el control RBAC de 3 roles (`ADMIN`, `ANALYST`, `VIEWER`) restringe quién puede ver qué.

5. **«¿Qué coste adicional tiene aplicar vuestras 3 medidas de mejora?»**
   * *Respuesta (Dani):* Muy bajo: unas 4–6 horas para la tarea de archivado y paginación estricta, y alrededor de 6 horas para validar accesibilidad WCAG AA y modo oscuro. Además, evitar Electron nos *ahorra* horas de empaquetado multiplataforma y reduce la factura de servidor de nuestros clientes pymes.

6. **«¿Qué papel juegan los proveedores TIC en vuestro análisis de sostenibilidad?»**
   * *Respuesta (Diego/Dani):* Clave en Gobernanza y Ambiental: en la tabla `tic_providers` controlamos su criticidad y revisiones contractuales para cumplir DORA, y como criterio responsable incluimos priorizar proveedores de hosting (como *HostingSur*) que operen con energía renovable y gestión certificada de residuos de servidores.
