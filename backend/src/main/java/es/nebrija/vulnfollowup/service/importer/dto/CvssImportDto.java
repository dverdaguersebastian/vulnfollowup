package es.nebrija.vulnfollowup.service.importer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * DTO de entrada para la valoración CVSS en los ficheros JSON de importación.
 */
public record CvssImportDto(
        String version,
        @JsonProperty("vector_string") String vectorString,
        @JsonProperty("base_score") BigDecimal baseScore,
        String severity
) {
}
