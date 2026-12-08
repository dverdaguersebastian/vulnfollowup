package es.nebrija.vulnfollowup.web.dto;

import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Environment;

import java.time.LocalDateTime;

/**
 * DTO de salida para activos tecnológicos, evitando exponer proxies LAZY.
 */
public record AssetResponseDto(
        Long id,
        String name,
        String type,
        Environment environment,
        String manager,
        AssetStatus status,
        Long providerId,
        String providerName,
        String description,
        LocalDateTime createdAt
) {
}
