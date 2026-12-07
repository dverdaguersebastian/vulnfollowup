package es.nebrija.vulnfollowup.dto.provider;

import es.nebrija.vulnfollowup.model.enums.Criticality;

import java.time.LocalDate;
import java.util.List;

public record ProviderResponseDto(
        Long id,
        String name,
        String serviceProvided,
        Criticality criticality,
        String contractRef,
        LocalDate contractStartDate,
        LocalDate contractReviewDate,
        String contactName,
        String contactEmail,
        String contactPhone,
        Boolean isActive,
        String doraStatus,
        List<String> riskReasons,
        List<ProviderAssetDto> assets
) {
}
