package es.nebrija.vulnfollowup.service;

import es.nebrija.vulnfollowup.dto.provider.ProviderReportDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderRequestDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderResponseDto;
import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.TicProvider;
import es.nebrija.vulnfollowup.model.entity.Vulnerability;
import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Criticality;
import es.nebrija.vulnfollowup.model.enums.CvssVersion;
import es.nebrija.vulnfollowup.model.enums.Environment;
import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import es.nebrija.vulnfollowup.repository.AssetRepository;
import es.nebrija.vulnfollowup.repository.TicProviderRepository;
import es.nebrija.vulnfollowup.repository.VulnerabilityRepository;
import es.nebrija.vulnfollowup.service.impl.TicProviderServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicProviderServiceTest {

    @Mock
    private TicProviderRepository providerRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private VulnerabilityRepository vulnerabilityRepository;

    @InjectMocks
    private TicProviderServiceImpl providerService;

    @Test
    @DisplayName("Regla DORA: proveedor crítico con CVE crítica abierta debe marcarse EN_RIESGO")
    void criticalProviderWithOpenCriticalCveShouldBeMarkedAtRisk() {
        TicProvider provider = new TicProvider("CloudShield S.L.", "WAF", Criticality.CRITICA, LocalDate.now().plusMonths(6));
        provider.setId(1L);

        Asset asset = new Asset("API Pagos", "API", Environment.PRODUCCION, "Ana", AssetStatus.ACTIVO);
        asset.setId(10L);
        asset.setProvider(provider);

        Vulnerability criticalOpen = new Vulnerability("CVE-2024-3094", "XZ Utils", "Desc", VulnerabilityStatus.ABIERTA, LocalDate.now().minusDays(5));
        criticalOpen.setId(100L);
        criticalOpen.setTargetResolutionDate(LocalDate.now().plusDays(7));
        criticalOpen.addAsset(asset);
        criticalOpen.addCvssAssessment(new CvssAssessment(CvssVersion.V3_1, "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H", new BigDecimal("10.0"), Severity.CRITICA));

        when(providerRepository.findAll()).thenReturn(List.of(provider));
        when(assetRepository.findByProviderId(1L)).thenReturn(List.of(asset));
        when(vulnerabilityRepository.findDistinctByAssetsProviderIdAndStatusIn(eq(1L), any()))
                .thenReturn(List.of(criticalOpen));

        List<ProviderResponseDto> result = providerService.findAllProviders();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).doraStatus()).isEqualTo("EN_RIESGO");
        assertThat(result.get(0).riskReasons()).containsExactly("Proveedor crítico con vulnerabilidades críticas abiertas");
        assertThat(result.get(0).assets()).extracting("name").containsExactly("API Pagos");
    }

    @Test
    @DisplayName("Regla DORA: proveedor con fecha de revisión vencida debe marcarse EN_RIESGO")
    void providerWithExpiredReviewDateShouldBeMarkedAtRisk() {
        TicProvider provider = new TicProvider("HostingSur", "Cloud", Criticality.MEDIA, LocalDate.now().minusDays(1));
        provider.setId(2L);

        when(providerRepository.findById(2L)).thenReturn(Optional.of(provider));
        when(assetRepository.findByProviderId(2L)).thenReturn(List.of());
        when(vulnerabilityRepository.findDistinctByAssetsProviderIdAndStatusIn(eq(2L), any()))
                .thenReturn(List.of());

        ProviderReportDto report = providerService.getProviderReport(2L);

        assertThat(report.doraStatus()).isEqualTo("EN_RIESGO");
        assertThat(report.riskReasons()).anyMatch(r -> r.contains("Revisión contractual vencida"));
    }

    @Test
    @DisplayName("Regla DORA: proveedor crítico sin CVEs críticas y revisión vigente es CONFORME")
    void criticalProviderWithoutCriticalCveAndValidDateShouldBeCompliant() {
        TicProvider provider = new TicProvider("SafeCloud", "IAM", Criticality.CRITICA, LocalDate.now().plusDays(90));
        provider.setId(3L);

        Vulnerability highOpen = new Vulnerability("CVE-2024-21626", "runc", "Desc", VulnerabilityStatus.PENDIENTE_REMEDIACION, LocalDate.now().minusDays(3));
        highOpen.setId(101L);
        highOpen.addCvssAssessment(new CvssAssessment(CvssVersion.V3_1, "CVSS:3.1/AV:L/AC:L/PR:N/UI:R/S:C/C:H/I:H/A:H", new BigDecimal("8.6"), Severity.ALTA));

        when(providerRepository.findById(3L)).thenReturn(Optional.of(provider));
        when(assetRepository.findByProviderId(3L)).thenReturn(List.of());
        when(vulnerabilityRepository.findDistinctByAssetsProviderIdAndStatusIn(eq(3L), any()))
                .thenReturn(List.of(highOpen));

        ProviderReportDto report = providerService.getProviderReport(3L);

        assertThat(report.doraStatus()).isEqualTo("CONFORME");
        assertThat(report.riskReasons()).isEmpty();
        assertThat(report.pendingVulnerabilities()).hasSize(1);
    }

    @Test
    @DisplayName("createProvider rechaza nombres duplicados y getProviderReport lanza 404 si no existe")
    void shouldValidateDuplicatesAndMissingProvider() {
        ProviderRequestDto req = new ProviderRequestDto(
                "Duplicado S.L.", "Backup", Criticality.BAJA,
                "CT-1", LocalDate.now(), LocalDate.now().plusMonths(12),
                "Marta", "marta@test.es", null, true
        );
        when(providerRepository.existsByName("Duplicado S.L.")).thenReturn(true);

        assertThatThrownBy(() -> providerService.createProvider(req))
                .isInstanceOf(IllegalArgumentException.class);

        when(providerRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> providerService.getProviderReport(999L))
                .isInstanceOf(NoSuchElementException.class);
    }
}
