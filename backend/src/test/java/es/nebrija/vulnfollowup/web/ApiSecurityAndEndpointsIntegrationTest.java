package es.nebrija.vulnfollowup.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.nebrija.vulnfollowup.model.entity.AuditLog;
import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.RemediationComment;
import es.nebrija.vulnfollowup.repository.AuditLogRepository;
import es.nebrija.vulnfollowup.repository.CvssAssessmentRepository;
import es.nebrija.vulnfollowup.repository.RemediationCommentRepository;
import es.nebrija.vulnfollowup.repository.VulnerabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityAndEndpointsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private VulnerabilityRepository vulnerabilityRepository;

    @Autowired
    private CvssAssessmentRepository cvssAssessmentRepository;

    @Autowired
    private RemediationCommentRepository remediationCommentRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM audit_logs");
        jdbcTemplate.execute("DELETE FROM remediation_comments");
        jdbcTemplate.execute("DELETE FROM cvss_assessments");
        jdbcTemplate.execute("DELETE FROM vulnerability_assets");
        jdbcTemplate.execute("DELETE FROM vulnerabilities");
        jdbcTemplate.execute("DELETE FROM assets");
        jdbcTemplate.execute("DELETE FROM tic_providers");
        jdbcTemplate.execute("DELETE FROM users");

        jdbcTemplate.update(
                "INSERT INTO users (id, username, password_hash, full_name, email, role, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, TRUE, CURRENT_TIMESTAMP)",
                1L, "admin_demo", passwordEncoder.encode("Admin1234!"), "Elena Martín (Admin)", "admin.demo@vulnfollowup.local", "ADMIN");
        jdbcTemplate.update(
                "INSERT INTO users (id, username, password_hash, full_name, email, role, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, TRUE, CURRENT_TIMESTAMP)",
                2L, "analyst_demo", passwordEncoder.encode("Analyst1234!"), "Diego Verdaguer (Analyst)", "analyst.demo@vulnfollowup.local", "ANALYST");
        jdbcTemplate.update(
                "INSERT INTO users (id, username, password_hash, full_name, email, role, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, TRUE, CURRENT_TIMESTAMP)",
                3L, "viewer_demo", passwordEncoder.encode("Viewer1234!"), "Dani Daroca (Viewer)", "viewer.demo@vulnfollowup.local", "VIEWER");

        jdbcTemplate.update(
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (1, 'HostingSur S.L.', 'Alojamiento Cloud y CDN', 'ALTA', DATE '2026-12-01', TRUE, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (2, 'CloudShield Iberia S.L.', 'WAF y Pasarela API', 'CRITICA', DATE '2026-11-15', TRUE, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (3, 'FinData Backup S.A.', 'Backups', 'MEDIA', DATE '2027-06-30', TRUE, CURRENT_TIMESTAMP)");

        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (1, 'API de pagos', 'API', 'PRODUCCION', 'Ana López', 'ACTIVO', 2, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (2, 'Base de datos Clientes', 'BBDD', 'PREPRODUCCION', 'Carlos Ruiz', 'ACTIVO', 3, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (3, 'Servidor de Aplicaciones Core', 'SERVIDOR_APP', 'PRODUCCION', 'Elena Martín', 'ACTIVO', 1, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (4, 'Portal Web Banca Empresas', 'WEB', 'PRODUCCION', 'Ana López', 'ACTIVO', 1, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (5, 'Servicio de Auditoría y Logs', 'SERVICIO', 'DESARROLLO', 'Carlos Ruiz', 'MANTENIMIENTO', NULL, CURRENT_TIMESTAMP)");
    }

    @Test
    @DisplayName("Login válido genera JWT y registra LOGIN en audit_logs; contraseña errónea devuelve 401")
    void shouldAuthenticateAndRejectInvalidCredentials() throws Exception {
        String token = loginAndExtractToken("analyst_demo", "Analyst1234!");
        assertThat(token).isNotBlank();

        List<AuditLog> logs = auditLogRepository.findAll();
        assertThat(logs).anyMatch(l -> "LOGIN".equals(l.getAction()) && "USER".equals(l.getEntityType()));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"analyst_demo","password":"WrongPassword!"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Peticiones sin JWT a rutas protegidas devuelven 401 Unauthorized en JSON")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/vulnerabilities"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("RBAC: VIEWER puede leer (200) pero recibe 403 Forbidden en cualquier operación de escritura")
    void shouldEnforceReadOnlyForViewerRole() throws Exception {
        String viewerToken = loginAndExtractToken("viewer_demo", "Viewer1234!");

        mockMvc.perform(get("/api/assets").header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));

        mockMvc.perform(get("/api/vulnerabilities").header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/dashboard/summary").header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/assets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Nuevo Activo","type":"API","environment":"DESARROLLO","manager":"Dani"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(patch("/api/vulnerabilities/1/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"newStatus":"RESUELTA","comment":"Intento sin permiso"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        MockMultipartFile file = new MockMultipartFile("file", "vulns.json", "application/json", "[]".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/vulnerabilities/import")
                        .file(file)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Flujo completo ANALYST/ADMIN: CRUD activos, alta vulnerabilidad, cambio de estado, assessment CVSS, importación y dashboard")
    void shouldExecuteFullAuthenticatedApiWorkflow() throws Exception {
        String adminToken = loginAndExtractToken("admin_demo", "Admin1234!");
        String analystToken = loginAndExtractToken("analyst_demo", "Analyst1234!");

        // 1. POST y PUT /api/assets
        MvcResult assetResult = mockMvc.perform(post("/api/assets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Pasarela OAuth2",
                                  "type": "SERVICIO",
                                  "environment": "PRODUCCION",
                                  "manager": "Elena Martín",
                                  "status": "ACTIVO",
                                  "providerId": 1,
                                  "description": "Servidor de identidad"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pasarela OAuth2"))
                .andExpect(jsonPath("$.providerName").value("HostingSur S.L."))
                .andReturn();

        long createdAssetId = objectMapper.readTree(assetResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/assets/" + createdAssetId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Pasarela OAuth2 v2",
                                  "type": "SERVICIO",
                                  "environment": "PRODUCCION",
                                  "manager": "Elena Martín",
                                  "status": "MANTENIMIENTO",
                                  "providerId": 1,
                                  "description": "Actualizado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MANTENIMIENTO"));

        // 2. POST /api/vulnerabilities + GET filtrado + GET /{id}
        MvcResult vulnResult = mockMvc.perform(post("/api/vulnerabilities")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cveId": "CVE-2026-5001",
                                  "title": "Fallo crítico de autenticación",
                                  "description": "Bypass de firma JWT en gateway",
                                  "status": "ABIERTA",
                                  "reportedDate": "2026-12-01",
                                  "assignedToUserId": 2,
                                  "assetIds": [1, 3],
                                  "cvss": {
                                    "version": "3.1",
                                    "vectorString": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
                                    "baseScore": 9.8,
                                    "severity": "CRITICA",
                                    "notes": "Evaluación inicial"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cveId").value("CVE-2026-5001"))
                .andExpect(jsonPath("$.assets.length()").value(2))
                .andExpect(jsonPath("$.cvssAssessments[0].isCurrent").value(true))
                .andReturn();

        long vulnId = objectMapper.readTree(vulnResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/vulnerabilities")
                        .param("severity", "CRITICA")
                        .param("assetId", "1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cveId").value("CVE-2026-5001"));

        mockMvc.perform(get("/api/vulnerabilities/" + vulnId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedToUsername").value("analyst_demo"));

        // 3. PATCH /api/vulnerabilities/{id}/status: sin evidencia -> 400; con evidencia -> 200 + RemediationComment + audit_logs
        mockMvc.perform(patch("/api/vulnerabilities/" + vulnId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"newStatus":"RESUELTA","comment":"   "}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/vulnerabilities/" + vulnId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"newStatus":"PENDIENTE_REMEDIACION","comment":"Parche aplicado en preproducción (PR #42)"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDIENTE_REMEDIACION"))
                .andExpect(jsonPath("$.remediationComments[0].authorUsername").value("analyst_demo"));

        List<RemediationComment> comments = remediationCommentRepository.findByVulnerabilityIdOrderByCreatedAtDesc(vulnId);
        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).getPreviousStatus().name()).isEqualTo("ABIERTA");

        // 4. POST /api/vulnerabilities/{id}/assessment: invalido -> 400; valido -> 201 y rota isCurrent
        mockMvc.perform(post("/api/vulnerabilities/" + vulnId + "/assessment")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "version": "4.0",
                                  "vectorString": "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:N/VA:N/SC:N/SI:N/SA:N",
                                  "baseScore": 8.7,
                                  "severity": "MEDIA"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/vulnerabilities/" + vulnId + "/assessment")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "version": "4.0",
                                  "vectorString": "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:N/VA:N/SC:N/SI:N/SA:N",
                                  "baseScore": 8.7,
                                  "severity": "ALTA",
                                  "notes": "Reevaluado con CVSS 4.0"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cvssAssessments.length()").value(2));

        List<CvssAssessment> currentList = cvssAssessmentRepository.findByVulnerabilityIdAndIsCurrentTrue(vulnId);
        assertThat(currentList).hasSize(1);
        assertThat(currentList.get(0).getBaseScore()).isEqualByComparingTo("8.7");

        // 5. POST /api/vulnerabilities/import (válido >=20 y luego erróneo con rollback)
        byte[] realDatasetBytes = Files.readAllBytes(Path.of("..", "data", "vulnerabilities.json").normalize());
        MockMultipartFile validFile = new MockMultipartFile("file", "vulnerabilities.json", "application/json", realDatasetBytes);

        mockMvc.perform(multipart("/api/vulnerabilities/import")
                        .file(validFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedCount").value(20));

        long countBeforeBadImport = vulnerabilityRepository.count();
        String badJson = """
                [
                  {
                    "cve_id": "CVE-2026-9999",
                    "title": "Inválido",
                    "description": "Incoherencia CVSS",
                    "status": "ABIERTA",
                    "reported_date": "2026-12-01",
                    "cvss": {
                      "version": "3.1",
                      "vector_string": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
                      "base_score": 9.8,
                      "severity": "BAJA"
                    },
                    "affected_assets": [1]
                  }
                ]
                """;
        MockMultipartFile invalidFile = new MockMultipartFile("file", "bad.json", "application/json", badJson.getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/vulnerabilities/import")
                        .file(invalidFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").exists());

        assertThat(vulnerabilityRepository.count()).isEqualTo(countBeforeBadImport);

        // 6. GET /api/dashboard/summary (DAO JDBC)
        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVulnerabilities").value(21))
                .andExpect(jsonPath("$.totalAssets").value(6))
                .andExpect(jsonPath("$.activeProviders").value(3));

        assertThat(auditLogRepository.findAll())
                .extracting(AuditLog::getAction)
                .contains("LOGIN", "CREATE", "UPDATE", "UPDATE_STATUS", "ADD_ASSESSMENT", "IMPORT_JSON");
    }

    private String loginAndExtractToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of("username", username, "password", password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
