package es.nebrija.vulnfollowup.web.controller;

import es.nebrija.vulnfollowup.concurrency.AsyncJobDto;
import es.nebrija.vulnfollowup.concurrency.AsyncTaskService;
import es.nebrija.vulnfollowup.concurrency.ConcurrentMetricsDto;
import es.nebrija.vulnfollowup.concurrency.ConcurrentMetricsRegistry;
import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controlador REST para tareas pesadas asíncronas sobre ExecutorService (/api/jobs).
 */
@RestController
@RequestMapping("/api/jobs")
public class AsyncJobController {

    private final AsyncTaskService asyncTaskService;
    private final ConcurrentMetricsRegistry metricsRegistry;
    private final UserRepository userRepository;

    public AsyncJobController(AsyncTaskService asyncTaskService,
                              ConcurrentMetricsRegistry metricsRegistry,
                              UserRepository userRepository) {
        this.asyncTaskService = asyncTaskService;
        this.metricsRegistry = metricsRegistry;
        this.userRepository = userRepository;
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AsyncJobDto> submitImportMultipart(@RequestParam("file") MultipartFile file,
                                                             Authentication authentication,
                                                             HttpServletRequest httpRequest) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo JSON subido está vacío");
        }
        User actor = resolveActor(authentication);
        AsyncJobDto job = asyncTaskService.submitAsyncImport(
                file.getBytes(), actor.getId(), actor.getUsername(), httpRequest.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AsyncJobDto> submitImportRawJson(@RequestBody byte[] rawJson,
                                                           Authentication authentication,
                                                           HttpServletRequest httpRequest) {
        if (rawJson == null || rawJson.length == 0) {
            throw new IllegalArgumentException("El cuerpo JSON no puede estar vacío");
        }
        User actor = resolveActor(authentication);
        AsyncJobDto job = asyncTaskService.submitAsyncImport(
                rawJson, actor.getId(), actor.getUsername(), httpRequest.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @PostMapping("/report")
    public ResponseEntity<AsyncJobDto> submitSummaryReport(Authentication authentication,
                                                           HttpServletRequest httpRequest) {
        User actor = resolveActor(authentication);
        AsyncJobDto job = asyncTaskService.submitAsyncSummaryReport(
                actor.getId(), actor.getUsername(), httpRequest.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @GetMapping
    public ResponseEntity<List<AsyncJobDto>> listJobs() {
        return ResponseEntity.ok(asyncTaskService.listJobs());
    }

    @GetMapping("/metrics")
    public ResponseEntity<ConcurrentMetricsDto> getMetrics() {
        return ResponseEntity.ok(metricsRegistry.snapshot());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<AsyncJobDto> getJob(@PathVariable String jobId) {
        return ResponseEntity.ok(asyncTaskService.getJob(jobId));
    }

    private User resolveActor(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Usuario autenticado no encontrado"));
    }
}
