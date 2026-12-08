package es.nebrija.vulnfollowup.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO de entrada validado para registrar una valoración CVSS v3.1 o v4.0.
 */
public record CvssRequestDto(
        @NotBlank(message = "La versión CVSS ('3.1' o '4.0') es obligatoria")
        String version,

        @NotBlank(message = "El vector CVSS es obligatorio")
        String vectorString,

        @NotNull(message = "La puntuación baseScore es obligatoria")
        @DecimalMin(value = "0.0", message = "baseScore no puede ser inferior a 0.0")
        @DecimalMax(value = "10.0", message = "baseScore no puede ser superior a 10.0")
        BigDecimal baseScore,

        @NotBlank(message = "La severidad cualitativa es obligatoria")
        String severity,

        String notes
) {
}
