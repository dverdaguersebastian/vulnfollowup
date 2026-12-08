package es.nebrija.vulnfollowup.web.dto;

import es.nebrija.vulnfollowup.model.enums.Severity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de salida para valoraciones CVSS registradas en una vulnerabilidad.
 */
public record CvssResponseDto(
        Long id,
        String version,
        String vectorString,
        BigDecimal baseScore,
        Severity severity,
        Boolean isCurrent,
        LocalDateTime assessmentDate,
        String notes
) {
}
