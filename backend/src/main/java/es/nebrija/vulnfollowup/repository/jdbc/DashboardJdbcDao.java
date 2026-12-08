package es.nebrija.vulnfollowup.repository.jdbc;

import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import es.nebrija.vulnfollowup.web.dto.DashboardSummaryDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO basado en JDBC puro (JdbcTemplate) para consultas analíticas y métricas agregadas
 * del dashboard, evitando la sobrecarga de hidratar grafos completos de entidades JPA.
 */
@Repository
public class DashboardJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public DashboardJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardSummaryDto getSummary() {
        long totalVulnerabilities = queryCount("SELECT COUNT(*) FROM vulnerabilities");
        long totalAssets = queryCount("SELECT COUNT(*) FROM assets");
        long activeProviders = queryCount("SELECT COUNT(*) FROM tic_providers WHERE is_active = TRUE");

        Double avgRaw = jdbcTemplate.queryForObject(
                "SELECT COALESCE(ROUND(AVG(base_score), 1), 0.0) FROM cvss_assessments WHERE is_current = TRUE",
                Double.class
        );
        double averageBaseScore = avgRaw != null ? avgRaw : 0.0;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (VulnerabilityStatus status : VulnerabilityStatus.values()) {
            byStatus.put(status.name(), 0L);
        }
        jdbcTemplate.query(
                "SELECT status, COUNT(*) AS total FROM vulnerabilities GROUP BY status",
                rs -> {
                    byStatus.put(rs.getString("status"), rs.getLong("total"));
                }
        );

        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (Severity severity : Severity.values()) {
            bySeverity.put(severity.name(), 0L);
        }
        jdbcTemplate.query(
                "SELECT c.severity, COUNT(DISTINCT v.id) AS total " +
                        "FROM vulnerabilities v " +
                        "JOIN cvss_assessments c ON c.vulnerability_id = v.id " +
                        "WHERE c.is_current = TRUE " +
                        "GROUP BY c.severity",
                rs -> {
                    bySeverity.put(rs.getString("severity"), rs.getLong("total"));
                }
        );

        return new DashboardSummaryDto(
                totalVulnerabilities,
                totalAssets,
                activeProviders,
                averageBaseScore,
                byStatus,
                bySeverity
        );
    }

    private long queryCount(String sql) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }
}
