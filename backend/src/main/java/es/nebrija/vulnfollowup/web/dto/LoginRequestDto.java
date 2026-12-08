package es.nebrija.vulnfollowup.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para autenticación por usuario y contraseña.
 */
public record LoginRequestDto(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
