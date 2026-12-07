package es.nebrija.vulnfollowup.service.impl;

import es.nebrija.vulnfollowup.dto.provider.ProviderAssetDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderPendingVulnerabilityDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderReportDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderRequestDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderResponseDto;
import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.TicProvider;
import es.nebrija.vulnfollowup.model.entity.Vulnerability;
import es.nebrija.vulnfollowup.model.enums.Criticality;
import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import es.nebrija.vulnfollowup.repository.AssetRepository;
import es.nebrija.vulnfollowup.repository.TicProviderRepository;
import es.nebrija.vulnfollowup.repository.VulnerabilityRepository;
import es.nebrija.vulnfollowup.service.TicProviderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TicProviderServiceImpl implements TicProviderService {

    public static final String STATUS_CONFORME = "CONFORME";
    public static final String STATUS_EN_RIESGO = "EN_RIESGO";

    private static final List<VulnerabilityStatus> PENDING_STATUSES = List.of(
            VulnerabilityStatus.ABIERTA,
            VulnerabilityStatus.PENDIENTE_REMEDIACION
    );

    private final TicProviderRepository providerRepository;
    private final AssetRepository assetRepository;
    private final VulnerabilityRepository vulnerabilityRepository;

    public TicProviderServiceImpl(TicProviderRepository providerRepository,
                                  AssetRepository assetRepository,
                                  VulnerabilityRepository vulnerabilityRepository) {
        this.providerRepository = providerRepository;
        this.assetRepository = assetRepository;
        this.vulnerabilityRepository = vulnerabilityRepository;
    }

    @Override
    public List<ProviderResponseDto> findAllProviders() {
        return providerRepository.findAll().stream()
                .map(this::mapProvider)
                .toList();
    }

    @Override
    @Transactional
    public ProviderResponseDto createProvider(ProviderRequestDto request) {
        String name = request.name().trim();
        if (providerRepository.existsByName(name)) {
            throw new IllegalArgumentException("Ya existe un proveedor TIC con el nombre: " + name);
        }
        TicProvider entity = new TicProvider();
        copyRequest(entity, request, name);
        return mapProvider(providerRepository.save(entity));
    }

    @Override
    @Transactional
    public ProviderResponseDto updateProvider(Long id, ProviderRequestDto request) {
        TicProvider entity = providerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Proveedor TIC no encontrado: " + id));
        String name = request.name().trim();
        if (!entity.getName().equalsIgnoreCase(name) && providerRepository.existsByName(name)) {
            throw new IllegalArgumentException("Ya existe otro proveedor TIC con el nombre: " + name);
        }
        copyRequest(entity, request, name);
        return mapProvider(providerRepository.save(entity));
    }

    @Override
    public ProviderReportDto getProviderReport(Long id) {
        TicProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Proveedor TIC no encontrado: " + id));

        List<ProviderAssetDto> assets = findProviderAssets(id);
        List<Vulnerability> pending = vulnerabilityRepository
                .findDistinctByAssetsProviderIdAndStatusIn(id, PENDING_STATUSES);

        List<String> reasons = computeDoraRiskReasons(provider, pending);
        String doraStatus = reasons.isEmpty() ? STATUS_CONFORME : STATUS_EN_RIESGO;

        List<ProviderPendingVulnerabilityDto> pendingDtos = pending.stream()
                .map(v -> mapPendingVulnerability(v, id))
                .sorted(Comparator
                        .comparing(ProviderPendingVulnerabilityDto::baseScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ProviderPendingVulnerabilityDto::targetResolutionDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        return new ProviderReportDto(
                provider.getId(),
                provider.getName(),
                provider.getCriticality(),
                provider.getContractReviewDate(),
                doraStatus,
                reasons,
                assets,
                pendingDtos
        );
    }

    private ProviderResponseDto mapProvider(TicProvider provider) {
        List<ProviderAssetDto> assets = findProviderAssets(provider.getId());
        List<Vulnerability> pending = vulnerabilityRepository
                .findDistinctByAssetsProviderIdAndStatusIn(provider.getId(), PENDING_STATUSES);
        List<String> reasons = computeDoraRiskReasons(provider, pending);
        String doraStatus = reasons.isEmpty() ? STATUS_CONFORME : STATUS_EN_RIESGO;

        return new ProviderResponseDto(
                provider.getId(),
                provider.getName(),
                provider.getServiceProvided(),
                provider.getCriticality(),
                provider.getContractRef(),
                provider.getContractStartDate(),
                provider.getContractReviewDate(),
                provider.getContactName(),
                provider.getContactEmail(),
                provider.getContactPhone(),
                provider.getIsActive(),
                doraStatus,
                reasons,
                assets
        );
    }

    private List<ProviderAssetDto> findProviderAssets(Long providerId) {
        return assetRepository.findByProviderId(providerId).stream()
                .map(ProviderAssetDto::fromEntity)
                .toList();
    }

    private List<String> computeDoraRiskReasons(TicProvider provider, List<Vulnerability> pending) {
        List<String> reasons = new ArrayList<>();
        if (provider.getContractReviewDate() != null && provider.getContractReviewDate().isBefore(LocalDate.now())) {
            reasons.add("Revisión contractual vencida (" + provider.getContractReviewDate() + ")");
        }
        if (provider.getCriticality() == Criticality.CRITICA && hasOpenCriticalCve(pending)) {
            reasons.add("Proveedor crítico con vulnerabilidades críticas abiertas");
        }
        return reasons;
    }

    private boolean hasOpenCriticalCve(List<Vulnerability> pending) {
        return pending.stream()
                .map(this::findActiveAssessment)
                .flatMap(Optional::stream)
                .anyMatch(a -> a.getSeverity() == Severity.CRITICA);
    }

    private Optional<CvssAssessment> findActiveAssessment(Vulnerability vulnerability) {
        List<CvssAssessment> list = vulnerability.getCvssAssessments();
        if (list == null || list.isEmpty()) {
            return Optional.empty();
        }
        return list.stream()
                .filter(a -> Boolean.TRUE.equals(a.getIsCurrent()))
                .findFirst()
                .or(() -> Optional.of(list.get(list.size() - 1)));
    }

    private ProviderPendingVulnerabilityDto mapPendingVulnerability(Vulnerability v, Long providerId) {
        Optional<CvssAssessment> assessment = findActiveAssessment(v);
        List<String> assetNames = v.getAssets().stream()
                .filter(a -> a.getProvider() != null && providerId.equals(a.getProvider().getId()))
                .map(Asset::getName)
                .sorted()
                .toList();

        return new ProviderPendingVulnerabilityDto(
                v.getId(),
                v.getCveId(),
                v.getTitle(),
                v.getStatus(),
                assessment.map(CvssAssessment::getSeverity).orElse(null),
                assessment.map(CvssAssessment::getBaseScore).orElse(null),
                v.getTargetResolutionDate(),
                assetNames
        );
    }

    private void copyRequest(TicProvider entity, ProviderRequestDto req, String name) {
        entity.setName(name);
        entity.setServiceProvided(req.serviceProvided().trim());
        entity.setCriticality(req.criticality());
        entity.setContractRef(req.contractRef());
        entity.setContractStartDate(req.contractStartDate());
        entity.setContractReviewDate(req.contractReviewDate());
        entity.setContactName(req.contactName());
        entity.setContactEmail(req.contactEmail());
        entity.setContactPhone(req.contactPhone());
        if (req.isActive() != null) {
            entity.setIsActive(req.isActive());
        } else if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }
    }
}
