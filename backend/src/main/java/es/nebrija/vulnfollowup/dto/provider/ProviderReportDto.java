package es.nebrija.vulnfollowup.dto.provider;

import es.nebrija.vulnfollowup.model.enums.Criticality;

import java.time.LocalDate;
import java.util.List;

public record ProviderReportDto(
        Long providerId,
        String providerName,
        Criticality criticality,
        LocalDate contractReviewDate,
        String doraStatus,
        List<String> riskReasons,
        List<ProviderAssetDto> assets,
        List<ProviderPendingVulnerabilityDto> pendingVulnerabilities
) {
}
