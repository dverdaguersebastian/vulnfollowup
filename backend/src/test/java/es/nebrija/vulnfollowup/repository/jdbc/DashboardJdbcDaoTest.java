package es.nebrija.vulnfollowup.repository.jdbc;

import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.Vulnerability;
import es.nebrija.vulnfollowup.model.enums.CvssVersion;
import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import es.nebrija.vulnfollowup.repository.VulnerabilityRepository;
import es.nebrija.vulnfollowup.web.dto.DashboardSummaryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class DashboardJdbcDaoTest {

    @Autowired
    private DashboardJdbcDao dashboardJdbcDao;

    @Autowired
    private VulnerabilityRepository vulnerabilityRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (1, 'HostingSur S.L.', 'Cloud', 'ALTA', DATE '2026-12-01', TRUE, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO tic_providers (id, name, service_provided, criticality, contract_review_date, is_active, created_at) " +
                        "VALUES (2, 'Inactivo S.A.', 'Legacy', 'BAJA', DATE '2026-12-01', FALSE, CURRENT_TIMESTAMP)");

        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (1, 'API de pagos', 'API', 'PRODUCCION', 'Ana López', 'ACTIVO', 1, CURRENT_TIMESTAMP)");
        jdbcTemplate.update(
                "INSERT INTO assets (id, name, type, environment, manager, status, provider_id, created_at) " +
                        "VALUES (2, 'BBDD Clientes', 'BBDD', 'PREPRODUCCION', 'Carlos Ruiz', 'ACTIVO', 1, CURRENT_TIMESTAMP)");
    }

    @Test
    @DisplayName("Debe devolver métricas en 0 cuando no hay vulnerabilidades y contar activos/proveedores activos")
    void shouldReturnZeroedMetricsWhenNoVulnerabilitiesExist() {
        DashboardSummaryDto summary = dashboardJdbcDao.getSummary();

        assertThat(summary.totalVulnerabilities()).isZero();
        assertThat(summary.totalAssets()).isEqualTo(2L);
        assertThat(summary.activeProviders()).isEqualTo(1L);
        assertThat(summary.averageBaseScore()).isZero();
        assertThat(summary.byStatus()).hasSize(VulnerabilityStatus.values().length);
        assertThat(summary.bySeverity()).hasSize(Severity.values().length);
    }

    @Test
    @DisplayName("Debe calcular media y agrupaciones contando únicamente evaluaciones CVSS con is_current = TRUE")
    void shouldAggregateUsingOnlyCurrentCvssAssessments() {
        Vulnerability v1 = new Vulnerability("CVE-2026-1001", "Vuln 1", "Desc 1", VulnerabilityStatus.ABIERTA, LocalDate.of(2026, 11, 1));
        CvssAssessment oldAssessment = new CvssAssessment(CvssVersion.V3_1, "CVSS:3.1/AV:L/AC:H/PR:H/UI:R/S:U/C:L/I:N/A:N", new BigDecimal("2.0"), Severity.BAJA);
        oldAssessment.setIsCurrent(false);
        CvssAssessment currentAssessment = new CvssAssessment(CvssVersion.V3_1, "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", new BigDecimal("9.8"), Severity.CRITICA);
        currentAssessment.setIsCurrent(true);
        v1.addCvssAssessment(oldAssessment);
        v1.addCvssAssessment(currentAssessment);
        vulnerabilityRepository.save(v1);

        Vulnerability v2 = new Vulnerability("CVE-2026-1002", "Vuln 2", "Desc 2", VulnerabilityStatus.RESUELTA, LocalDate.of(2026, 11, 2));
        CvssAssessment v2Assessment = new CvssAssessment(CvssVersion.V3_1, "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:L/A:N", new BigDecimal("6.0"), Severity.MEDIA);
        v2Assessment.setIsCurrent(true);
        v2.addCvssAssessment(v2Assessment);
        vulnerabilityRepository.save(v2);

        DashboardSummaryDto summary = dashboardJdbcDao.getSummary();

        assertThat(summary.totalVulnerabilities()).isEqualTo(2L);
        assertThat(summary.averageBaseScore()).isEqualTo(7.9);
        assertThat(summary.byStatus())
                .containsEntry("ABIERTA", 1L)
                .containsEntry("RESUELTA", 1L)
                .containsEntry("CERRADA", 0L);
        assertThat(summary.bySeverity())
                .containsEntry("CRITICA", 1L)
                .containsEntry("MEDIA", 1L)
                .containsEntry("BAJA", 0L);
    }
}
