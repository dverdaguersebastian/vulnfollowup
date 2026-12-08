package es.nebrija.vulnfollowup.web.dto;

import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;

import java.time.LocalDateTime;

/**
 * DTO de salida para el historial de evidencias y cambios de estado.
 */
public record RemediationCommentDto(
        Long id,
        String commentText,
        VulnerabilityStatus previousStatus,
        VulnerabilityStatus newStatus,
        String authorUsername,
        LocalDateTime createdAt
) {
}
