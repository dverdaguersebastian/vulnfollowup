package es.nebrija.vulnfollowup.web.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato estándar de error JSON devuelto por @RestControllerAdvice.
 */
public record ApiErrorDto(
        int status,
        String error,
        String message,
        List<String> details,
        LocalDateTime timestamp
) {
    public ApiErrorDto {
        details = details == null ? List.of() : List.copyOf(details);
    }
}
