package es.nebrija.vulnfollowup.service;

import es.nebrija.vulnfollowup.dto.provider.ProviderReportDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderRequestDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderResponseDto;

import java.util.List;

public interface TicProviderService {

    List<ProviderResponseDto> findAllProviders();

    ProviderResponseDto createProvider(ProviderRequestDto request);

    ProviderResponseDto updateProvider(Long id, ProviderRequestDto request);

    ProviderReportDto getProviderReport(Long id);
}
