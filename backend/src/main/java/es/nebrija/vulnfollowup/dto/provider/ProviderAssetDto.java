package es.nebrija.vulnfollowup.dto.provider;

import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Environment;

public record ProviderAssetDto(
        Long id,
        String name,
        String type,
        Environment environment,
        String manager,
        AssetStatus status
) {
    public static ProviderAssetDto fromEntity(Asset asset) {
        return new ProviderAssetDto(
                asset.getId(),
                asset.getName(),
                asset.getType(),
                asset.getEnvironment(),
                asset.getManager(),
                asset.getStatus()
        );
    }
}
