package es.nebrija.vulnfollowup.web.dto;

/**
 * DTO de respuesta tras un login exitoso con token JWT y perfil RBAC.
 */
public record LoginResponseDto(
        String token,
        String tokenType,
        long expiresInMs,
        String username,
        String role
) {
}
