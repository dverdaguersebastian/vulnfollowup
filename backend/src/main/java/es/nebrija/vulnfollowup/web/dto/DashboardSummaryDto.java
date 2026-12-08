package es.nebrija.vulnfollowup.web.dto;

import java.util.Map;

/**
 * DTO de métricas agregadas del dashboard generado mediante DAO JDBC puro.
 */
public record DashboardSummaryDto(
        long totalVulnerabilities,
        long totalAssets,
        long activeProviders,
        double averageBaseScore,
        Map<String, Long> byStatus,
        Map<String, Long> bySeverity
) {
}
