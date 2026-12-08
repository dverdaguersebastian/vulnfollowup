package es.nebrija.vulnfollowup.web.advice;

import es.nebrija.vulnfollowup.service.importer.DatasetImportException;
import es.nebrija.vulnfollowup.web.dto.ApiErrorDto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Manejador global de excepciones REST que traduce errores de validación, seguridad,
 * dominio y persistencia a respuestas JSON homogéneas.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Error de validación en los datos enviados", details);
    }

    @ExceptionHandler(DatasetImportException.class)
    public ResponseEntity<ApiErrorDto> handleDatasetImport(DatasetImportException ex) {
        return build(HttpStatus.BAD_REQUEST, "Error en la importación JSON (rollback ejecutado)", ex.getErrors());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDto> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorDto> handleUnreadableBody(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "Formato de petición o parámetro inválido", List.of(ex.getMessage()));
    }

    @ExceptionHandler({BadCredentialsException.class, DisabledException.class})
    public ResponseEntity<ApiErrorDto> handleAuthErrors(Exception ex) {
        return build(HttpStatus.UNAUTHORIZED, "Credenciales inválidas o cuenta desactivada", List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "Permisos insuficientes para esta operación", List.of());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiErrorDto> handleNotFound(NoSuchElementException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorDto> handleConflict(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, "Conflicto de integridad de datos en base de datos", List.of());
    }

    private ResponseEntity<ApiErrorDto> build(HttpStatus status, String message, List<String> details) {
        ApiErrorDto body = new ApiErrorDto(
                status.value(),
                status.getReasonPhrase(),
                message,
                details,
                LocalDateTime.now()
        );
        return ResponseEntity.status(status).body(body);
    }
}
