package es.nebrija.vulnfollowup.concurrency;

import java.time.LocalDateTime;

/**
 * Instantánea consistente de métricas compartidas protegidas por ReentrantLock.
 */
public record ConcurrentMetricsDto(
        long totalImportsExecuted,
        long totalVulnerabilitiesImported,
        long totalReportsGenerated,
        long totalFailedJobs,
        LocalDateTime lastUpdatedAt
) {
}
