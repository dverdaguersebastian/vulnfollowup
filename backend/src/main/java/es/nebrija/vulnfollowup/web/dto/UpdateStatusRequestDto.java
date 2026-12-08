package es.nebrija.vulnfollowup.web.dto;

import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada para cambiar el estado de una vulnerabilidad aportando evidencia obligatoria (CU4).
 */
public record UpdateStatusRequestDto(
        @NotNull(message = "El nuevo estado es obligatorio")
        VulnerabilityStatus newStatus,

        @NotBlank(message = "La evidencia o comentario de remediación es obligatoria")
        String comment
) {
}
