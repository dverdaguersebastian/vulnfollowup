-- ==============================================================================
-- VulnFollowUp - Script DML de Carga Inicial Idempotente (CU1)
-- Proyecto Intermodular · 2.º DAM (Curso 2026-2027) · Instituto Nebrija FP
-- Módulos: Acceso a Datos (AD) y SGE (Proveedores TIC integrados en BD)
-- Contraseñas reales de demo (BCrypt coste 10):
--   admin_demo   -> Admin1234!
--   analyst_demo -> Analyst1234!
--   viewer_demo  -> Viewer1234!
-- ==============================================================================

/*!40101 SET NAMES utf8mb4 */;

-- 1. Usuarios de demostración (3 perfiles RBAC obligatorios: ADMIN, ANALYST, VIEWER)
INSERT IGNORE INTO users (id, username, password_hash, full_name, email, role, is_active) VALUES
(1, 'admin_demo',   '$2a$10$48aSwVyb65TYQOgKLN44guFbReRQ2UuHMvkpBN.qHIGA6Oku/UCxa', 'Elena Martín (Admin)',     'admin.demo@vulnfollowup.local',   'ADMIN',   TRUE),
(2, 'analyst_demo', '$2a$10$uiAoF.NhiatK0OVsucPnMeah1XnUJ2cwyFKt867Oc.LoI36MvNWO.', 'Diego Verdaguer (Analyst)', 'analyst.demo@vulnfollowup.local', 'ANALYST', TRUE),
(3, 'viewer_demo',  '$2a$10$flR4LX5dxM8Q0vuzcxDLn.qNhCCCjuLdJGwRIWpj2dDGZnQqEjtUm', 'Dani Daroca (Viewer)',     'viewer.demo@vulnfollowup.local',  'VIEWER',  TRUE);

-- 2. Proveedores TIC de prueba (integrados en BD según contexto DORA)
INSERT IGNORE INTO tic_providers (id, name, service_provided, criticality, contract_ref, contract_start_date, contract_review_date, contact_name, contact_email, contact_phone, is_active) VALUES
(1, 'HostingSur S.L.',         'Alojamiento Cloud y CDN',             'ALTA',    'CT-2025-09A', '2025-01-15', '2026-12-01', 'Laura Méndez',  'soporte@hostingsur.es',       '+34 900 11 22 33', TRUE),
(2, 'CloudShield Iberia S.L.', 'WAF y Pasarela API Financiera',       'CRITICA', 'CT-2025-14B', '2025-03-01', '2026-11-15', 'Javier Ortega', 'soc@cloudshield.es',          '+34 900 44 55 66', TRUE),
(3, 'FinData Backup S.A.',     'Copias de Seguridad y Continuidad',   'MEDIA',   'CT-2026-02C', '2026-02-01', '2027-06-30', 'Marta Serrano', 'continuidad@findatabackup.es', '+34 900 77 88 99', TRUE);

-- 3. Activos tecnológicos de prueba vinculados a sus proveedores TIC
INSERT IGNORE INTO assets (id, name, type, environment, manager, status, provider_id, description) VALUES
(1, 'API de pagos',                  'API',          'PRODUCCION',    'Ana López',    'ACTIVO',        2,    'API principal para la pasarela de pagos con tarjeta y validación PSD2.'),
(2, 'Base de datos Clientes',        'BBDD',         'PREPRODUCCION', 'Carlos Ruiz',  'ACTIVO',        3,    'Copia anonimizada y sincronizada para entornos de pruebas y auditoría.'),
(3, 'Servidor de Aplicaciones Core', 'SERVIDOR_APP', 'PRODUCCION',    'Elena Martín', 'ACTIVO',        1,    'Contenedor JVM principal que ejecuta la lógica de negocio financiera.'),
(4, 'Portal Web Banca Empresas',     'WEB',          'PRODUCCION',    'Ana López',    'ACTIVO',        1,    'Aplicación web SPA para gestión de tesorería de clientes corporativos.'),
(5, 'Servicio de Auditoría y Logs',  'SERVICIO',     'DESARROLLO',    'Carlos Ruiz',  'MANTENIMIENTO', NULL, 'Microservicio interno para recolección centralizada de trazas y evidencias.');
