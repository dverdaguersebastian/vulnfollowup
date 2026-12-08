package es.nebrija.vulnfollowup.web.dto;

import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada validado para creación y actualización de activos tecnológicos.
 */
public record AssetRequestDto(
        @NotBlank(message = "El nombre del activo es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String name,

        @NotBlank(message = "El tipo del activo es obligatorio")
        @Size(max = 50, message = "El tipo no puede superar 50 caracteres")
        String type,

        @NotNull(message = "El entorno (PRODUCCION, PREPRODUCCION, DESARROLLO) es obligatorio")
        Environment environment,

        @NotBlank(message = "El responsable (manager) del activo es obligatorio")
        @Size(max = 100, message = "El responsable no puede superar 100 caracteres")
        String manager,

        AssetStatus status,
        Long providerId,
        String description
) {
}
