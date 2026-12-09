package es.nebrija.vulnfollowup.concurrency;

import java.time.LocalDateTime;

/**
 * DTO de seguimiento de una tarea en segundo plano.
 */
public record AsyncJobDto(
        String jobId,
        String type,
        AsyncJobStatus status,
        String requestedBy,
        LocalDateTime createdAt,
        LocalDateTime finishedAt,
        String summary,
        String errorMessage
) {
}
