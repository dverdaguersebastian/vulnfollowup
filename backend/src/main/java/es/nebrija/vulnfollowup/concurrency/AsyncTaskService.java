package es.nebrija.vulnfollowup.concurrency;

import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.repository.UserRepository;
import es.nebrija.vulnfollowup.repository.jdbc.DashboardJdbcDao;
import es.nebrija.vulnfollowup.service.AuditLogService;
import es.nebrija.vulnfollowup.service.importer.DatasetImportException;
import es.nebrija.vulnfollowup.service.importer.VulnerabilityImportService;
import es.nebrija.vulnfollowup.service.importer.dto.ImportReport;
import es.nebrija.vulnfollowup.web.dto.DashboardSummaryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

/**
 * Servicio de ejecución asíncrona de procesos pesados sobre ExecutorService,
 * con seguimiento de estado en ConcurrentHashMap, logs seguros y actualización
 * sincronizada de métricas en ConcurrentMetricsRegistry.
 */
@Service
public class AsyncTaskService {

    private static final Logger log = LoggerFactory.getLogger(AsyncTaskService.class);

    private final ExecutorService executorService;
    private final VulnerabilityImportService vulnerabilityImportService;
    private final DashboardJdbcDao dashboardJdbcDao;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final ConcurrentMetricsRegistry metricsRegistry;
    private final Map<String, AsyncJobDto> jobs = new ConcurrentHashMap<>();

    public AsyncTaskService(@Qualifier("vulnTaskExecutor") ExecutorService executorService,
                            VulnerabilityImportService vulnerabilityImportService,
                            DashboardJdbcDao dashboardJdbcDao,
                            UserRepository userRepository,
                            AuditLogService auditLogService,
                            ConcurrentMetricsRegistry metricsRegistry) {
        this.executorService = executorService;
        this.vulnerabilityImportService = vulnerabilityImportService;
        this.dashboardJdbcDao = dashboardJdbcDao;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.metricsRegistry = metricsRegistry;
    }

    public AsyncJobDto submitAsyncImport(byte[] jsonPayload, Long actorId, String actorUsername, String ipAddress) {
        String jobId = UUID.randomUUID().toString();
        LocalDateTime createdAt = LocalDateTime.now();
        AsyncJobDto initial = new AsyncJobDto(
                jobId, "IMPORT_JSON", AsyncJobStatus.PENDING, actorUsername, createdAt, null, null, null
        );
        jobs.put(jobId, initial);

        executorService.submit(() -> executeImport(jobId, jsonPayload, actorId, actorUsername, createdAt, ipAddress));
        return initial;
    }

    public AsyncJobDto submitAsyncSummaryReport(Long actorId, String actorUsername, String ipAddress) {
        String jobId = UUID.randomUUID().toString();
        LocalDateTime createdAt = LocalDateTime.now();
        AsyncJobDto initial = new AsyncJobDto(
                jobId, "SUMMARY_REPORT", AsyncJobStatus.PENDING, actorUsername, createdAt, null, null, null
        );
        jobs.put(jobId, initial);

        executorService.submit(() -> executeSummaryReport(jobId, actorId, actorUsername, createdAt, ipAddress));
        return initial;
    }

    public AsyncJobDto getJob(String jobId) {
        AsyncJobDto job = jobs.get(jobId);
        if (job == null) {
            throw new NoSuchElementException("Tarea asíncrona no encontrada con jobId: " + jobId);
        }
        return job;
    }

    public List<AsyncJobDto> listJobs() {
        return jobs.values().stream()
                .sorted(Comparator.comparing(AsyncJobDto::createdAt).reversed())
                .toList();
    }

    private void executeImport(String jobId,
                               byte[] jsonPayload,
                               Long actorId,
                               String actorUsername,
                               LocalDateTime createdAt,
                               String ipAddress) {
        jobs.put(jobId, new AsyncJobDto(
                jobId, "IMPORT_JSON", AsyncJobStatus.RUNNING, actorUsername, createdAt, null, null, null
        ));
        log.info("Iniciando tarea asíncrona {} (IMPORT_JSON) solicitada por {} en hilo {}",
                jobId, actorUsername, Thread.currentThread().getName());
        try {
            ImportReport report = vulnerabilityImportService.importFromStream(new ByteArrayInputStream(jsonPayload));
            metricsRegistry.recordSuccessfulImport(report.importedCount());

            String summary = "Procesadas=" + report.totalProcessed()
                    + ", importadas=" + report.importedCount()
                    + ", omitidas=" + report.skippedDuplicates();

            User actor = actorId != null ? userRepository.findById(actorId).orElse(null) : null;
            auditLogService.record(actor, "IMPORT_ASYNC", "VULNERABILITY", jobId, summary, ipAddress);

            jobs.put(jobId, new AsyncJobDto(
                    jobId, "IMPORT_JSON", AsyncJobStatus.COMPLETED, actorUsername, createdAt, LocalDateTime.now(), summary, null
            ));
            log.info("Tarea asíncrona {} completada: {}", jobId, summary);
        } catch (DatasetImportException ex) {
            metricsRegistry.recordFailedJob();
            String errorMsg = "Validación/importación fallida (" + ex.getErrors().size() + " errores): "
                    + String.join(" | ", ex.getErrors());
            jobs.put(jobId, new AsyncJobDto(
                    jobId, "IMPORT_JSON", AsyncJobStatus.FAILED, actorUsername, createdAt, LocalDateTime.now(), null, errorMsg
            ));
            log.warn("Tarea asíncrona {} abortada con rollback: {} error(es)", jobId, ex.getErrors().size());
        } catch (Exception ex) {
            metricsRegistry.recordFailedJob();
            jobs.put(jobId, new AsyncJobDto(
                    jobId, "IMPORT_JSON", AsyncJobStatus.FAILED, actorUsername, createdAt, LocalDateTime.now(), null,
                    "Error interno procesando importación: " + ex.getClass().getSimpleName()
            ));
            log.error("Error inesperado en tarea asíncrona {}: {}", jobId, ex.getMessage());
        }
    }

    private void executeSummaryReport(String jobId,
                                      Long actorId,
                                      String actorUsername,
                                      LocalDateTime createdAt,
                                      String ipAddress) {
        jobs.put(jobId, new AsyncJobDto(
                jobId, "SUMMARY_REPORT", AsyncJobStatus.RUNNING, actorUsername, createdAt, null, null, null
        ));
        log.info("Iniciando tarea asíncrona {} (SUMMARY_REPORT) solicitada por {} en hilo {}",
                jobId, actorUsername, Thread.currentThread().getName());
        try {
            DashboardSummaryDto dto = dashboardJdbcDao.getSummary();
            metricsRegistry.recordReportGenerated();

            String summary = "Informe generado: vulnerabilidades=" + dto.totalVulnerabilities()
                    + ", activos=" + dto.totalAssets()
                    + ", proveedoresActivos=" + dto.activeProviders()
                    + ", mediaCVSS=" + dto.averageBaseScore();

            User actor = actorId != null ? userRepository.findById(actorId).orElse(null) : null;
            auditLogService.record(actor, "REPORT_ASYNC", "DASHBOARD", jobId, summary, ipAddress);

            jobs.put(jobId, new AsyncJobDto(
                    jobId, "SUMMARY_REPORT", AsyncJobStatus.COMPLETED, actorUsername, createdAt, LocalDateTime.now(), summary, null
            ));
            log.info("Tarea asíncrona {} completada: {}", jobId, summary);
        } catch (Exception ex) {
            metricsRegistry.recordFailedJob();
            jobs.put(jobId, new AsyncJobDto(
                    jobId, "SUMMARY_REPORT", AsyncJobStatus.FAILED, actorUsername, createdAt, LocalDateTime.now(), null,
                    "Error generando informe: " + ex.getClass().getSimpleName()
            ));
            log.error("Error inesperado generando informe en tarea {}: {}", jobId, ex.getMessage());
        }
    }
}
