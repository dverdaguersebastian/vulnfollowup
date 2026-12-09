package es.nebrija.vulnfollowup.concurrency;

/**
 * Estados del ciclo de vida de una tarea asíncrona ejecutada en ExecutorService.
 */
public enum AsyncJobStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED
}
