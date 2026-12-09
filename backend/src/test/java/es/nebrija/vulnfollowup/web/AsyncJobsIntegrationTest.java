package es.nebrija.vulnfollowup.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.nebrija.vulnfollowup.concurrency.AsyncJobStatus;
import es.nebrija.vulnfollowup.concurrency.ConcurrentMetricsRegistry;
import es.nebrija.vulnfollowup.model.entity.AuditLog;
import es.nebrija.vulnfollowup.repository.AuditLogRepository;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AsyncJobsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ConcurrentMetricsRegistry metricsRegistry;

    @Autowired
    private VulnerabilityRepository vulnerabilityRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @BeforeEach
    void setUp() {
        metricsRegistry.reset();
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
                        "VALUES (1, 'HostingSur S.L.', 'Cloud', 'ALTA', DATE '2026-12-01', TRUE, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (2, 'CloudShield Iberia S.L.', 'WAF', 'CRITICA', DATE '2026-11-15', TRUE, CURRENT_TIMESTAMP)");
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
    @DisplayName("RBAC: VIEWER no puede lanzar tareas asíncronas (403) pero sí consultar métricas (200)")
    void viewerCannotSubmitAsyncJobs() throws Exception {
        String viewerToken = loginAndExtractToken("viewer_demo", "Viewer1234!");

        mockMvc.perform(post("/api/jobs/report")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/jobs/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalImportsExecuted").value(0));
    }

    @Test
    @DisplayName("ExecutorService ejecuta importación JSON válida, informe resumen y rollback en segundo plano")
    void shouldExecuteAsyncImportReportAndRollbackProperly() throws Exception {
        String adminToken = loginAndExtractToken("admin_demo", "Admin1234!");
        String analystToken = loginAndExtractToken("analyst_demo", "Analyst1234!");

        // 1. Importación asíncrona válida (20 CVEs) -> 202 Accepted -> COMPLETED
        byte[] realDatasetBytes = Files.readAllBytes(Path.of("..", "data", "vulnerabilities.json").normalize());
        MockMultipartFile validFile = new MockMultipartFile("file", "vulnerabilities.json", "application/json", realDatasetBytes);

        MvcResult importSubmit = mockMvc.perform(multipart("/api/jobs/import")
                        .file(validFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").isNotEmpty())
                .andReturn();

        String importJobId = objectMapper.readTree(importSubmit.getResponse().getContentAsString()).get("jobId").asText();
        JsonNode completedImport = awaitTerminalJobState(importJobId, adminToken);

        assertThat(completedImport.get("status").asText()).isEqualTo(AsyncJobStatus.COMPLETED.name());
        assertThat(vulnerabilityRepository.count()).isEqualTo(20L);

        // 2. Importación asíncrona con error CVSS -> 202 Accepted -> FAILED + rollback intacto
        String invalidPayload = """
                [
                  {
                    "cve_id": "VFU-ASYNC-BAD",
                    "title": "Incoherente",
                    "description": "Debe fallar",
                    "status": "ABIERTA",
                    "reported_date": "2026-12-08",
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
        MvcResult failedSubmit = mockMvc.perform(post("/api/jobs/import")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isAccepted())
                .andReturn();

        String failedJobId = objectMapper.readTree(failedSubmit.getResponse().getContentAsString()).get("jobId").asText();
        JsonNode failedJob = awaitTerminalJobState(failedJobId, adminToken);

        assertThat(failedJob.get("status").asText()).isEqualTo(AsyncJobStatus.FAILED.name());
        assertThat(failedJob.get("errorMessage").asText()).contains("Incoherencia CVSS");
        assertThat(vulnerabilityRepository.count()).isEqualTo(20L);

        // 3. Informe resumen asíncrono -> 202 Accepted -> COMPLETED
        MvcResult reportSubmit = mockMvc.perform(post("/api/jobs/report")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isAccepted())
                .andReturn();

        String reportJobId = objectMapper.readTree(reportSubmit.getResponse().getContentAsString()).get("jobId").asText();
        JsonNode completedReport = awaitTerminalJobState(reportJobId, analystToken);

        assertThat(completedReport.get("status").asText()).isEqualTo(AsyncJobStatus.COMPLETED.name());
        assertThat(completedReport.get("summary").asText()).contains("vulnerabilidades=20");

        // 4. Verificar métricas protegidas por ReentrantLock y auditoría
        mockMvc.perform(get("/api/jobs/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalImportsExecuted").value(1))
                .andExpect(jsonPath("$.totalVulnerabilitiesImported").value(20))
                .andExpect(jsonPath("$.totalReportsGenerated").value(1))
                .andExpect(jsonPath("$.totalFailedJobs").value(1));

        assertThat(auditLogRepository.findAll())
                .extracting(AuditLog::getAction)
                .contains("IMPORT_ASYNC", "REPORT_ASYNC");
    }

    @Test
    @DisplayName("Colección Postman y entorno JSON deben existir en backend/tests/ y ser válidos")
    void postmanCollectionAndEnvironmentMustBeValidJson() throws Exception {
        Path testsDir = Path.of("tests").normalize();
        if (!Files.isDirectory(testsDir)) {
            testsDir = Path.of("backend", "tests").normalize();
        }
        Path collectionPath = testsDir.resolve("VulnFollowUp.postman_collection.json");
        Path envPath = testsDir.resolve("VulnFollowUp.local.postman_environment.json");

        assertThat(Files.isRegularFile(collectionPath)).isTrue();
        assertThat(Files.isRegularFile(envPath)).isTrue();

        JsonNode collection = objectMapper.readTree(Files.readString(collectionPath, StandardCharsets.UTF_8));
        JsonNode env = objectMapper.readTree(Files.readString(envPath, StandardCharsets.UTF_8));

        assertThat(collection.get("info").get("schema").asText()).contains("v2.1.0");
        assertThat(collection.get("item")).hasSize(6);
        assertThat(env.get("values"))
                .anyMatch(v -> "baseUrl".equals(v.get("key").asText())
                        && "https://localhost:8443".equals(v.get("value").asText()));
    }

    private JsonNode awaitTerminalJobState(String jobId, String token) throws Exception {
        long deadline = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < deadline) {
            MvcResult res = mockMvc.perform(get("/api/jobs/" + jobId)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
            String status = node.get("status").asText();
            if (AsyncJobStatus.COMPLETED.name().equals(status) || AsyncJobStatus.FAILED.name().equals(status)) {
                return node;
            }
            Thread.sleep(25);
        }
        throw new AssertionError("La tarea asíncrona " + jobId + " no finalizó dentro del tiempo esperado");
    }

    private String loginAndExtractToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
