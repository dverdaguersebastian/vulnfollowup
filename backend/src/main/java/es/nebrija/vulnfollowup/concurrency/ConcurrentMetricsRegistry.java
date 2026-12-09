package es.nebrija.vulnfollowup.concurrency;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Recurso compartido en memoria protegido mediante ReentrantLock para mantener
 * invariantes compuestas consistentes entre múltiples hilos del ExecutorService.
 */
@Component
public class ConcurrentMetricsRegistry {

    private final ReentrantLock lock = new ReentrantLock();

    private long totalImportsExecuted;
    private long totalVulnerabilitiesImported;
    private long totalReportsGenerated;
    private long totalFailedJobs;
    private LocalDateTime lastUpdatedAt;

    public void recordSuccessfulImport(int importedCount) {
        lock.lock();
        try {
            this.totalImportsExecuted++;
            this.totalVulnerabilitiesImported += Math.max(0, importedCount);
            this.lastUpdatedAt = LocalDateTime.now();
        } finally {
            lock.unlock();
        }
    }

    public void recordReportGenerated() {
        lock.lock();
        try {
            this.totalReportsGenerated++;
            this.lastUpdatedAt = LocalDateTime.now();
        } finally {
            lock.unlock();
        }
    }

    public void recordFailedJob() {
        lock.lock();
        try {
            this.totalFailedJobs++;
            this.lastUpdatedAt = LocalDateTime.now();
        } finally {
            lock.unlock();
        }
    }

    public ConcurrentMetricsDto snapshot() {
        lock.lock();
        try {
            return new ConcurrentMetricsDto(
                    totalImportsExecuted,
                    totalVulnerabilitiesImported,
                    totalReportsGenerated,
                    totalFailedJobs,
                    lastUpdatedAt
            );
        } finally {
            lock.unlock();
        }
    }

    public void reset() {
        lock.lock();
        try {
            this.totalImportsExecuted = 0;
            this.totalVulnerabilitiesImported = 0;
            this.totalReportsGenerated = 0;
            this.totalFailedJobs = 0;
            this.lastUpdatedAt = null;
        } finally {
            lock.unlock();
        }
    }
}
