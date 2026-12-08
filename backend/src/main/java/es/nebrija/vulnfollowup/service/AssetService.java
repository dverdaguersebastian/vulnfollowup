package es.nebrija.vulnfollowup.service;

import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.entity.TicProvider;
import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Environment;
import es.nebrija.vulnfollowup.repository.AssetRepository;
import es.nebrija.vulnfollowup.repository.TicProviderRepository;
import es.nebrija.vulnfollowup.web.dto.AssetRequestDto;
import es.nebrija.vulnfollowup.web.dto.AssetResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Servicio transaccional de gestión de activos tecnológicos y su vínculo con proveedores TIC.
 */
@Service
@Transactional(readOnly = true)
public class AssetService {

    private final AssetRepository assetRepository;
    private final TicProviderRepository ticProviderRepository;
    private final AuditLogService auditLogService;

    public AssetService(AssetRepository assetRepository,
                        TicProviderRepository ticProviderRepository,
                        AuditLogService auditLogService) {
        this.assetRepository = assetRepository;
        this.ticProviderRepository = ticProviderRepository;
        this.auditLogService = auditLogService;
    }

    public List<AssetResponseDto> findAll(Environment environment, AssetStatus status, Long providerId) {
        return assetRepository.findAll().stream()
                .filter(a -> environment == null || a.getEnvironment() == environment)
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> providerId == null || (a.getProvider() != null && providerId.equals(a.getProvider().getId())))
                .map(this::toDto)
                .toList();
    }

    public AssetResponseDto findById(Long id) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Activo no encontrado con id: " + id));
        return toDto(asset);
    }

    @Transactional
    public AssetResponseDto create(AssetRequestDto req, User actor, String ipAddress) {
        String normalizedName = req.name().trim();
        if (assetRepository.findByName(normalizedName).isPresent()) {
            throw new IllegalArgumentException("Ya existe un activo registrado con el nombre: " + normalizedName);
        }

        Asset asset = new Asset(
                normalizedName,
                req.type().trim(),
                req.environment(),
                req.manager().trim(),
                req.status() != null ? req.status() : AssetStatus.ACTIVO
        );
        asset.setDescription(req.description());
        asset.setProvider(resolveProvider(req.providerId()));

        Asset saved = assetRepository.save(asset);
        auditLogService.record(
                actor,
                "CREATE",
                "ASSET",
                String.valueOf(saved.getId()),
                "Alta de activo '" + saved.getName() + "' (" + saved.getEnvironment() + ")",
                ipAddress
        );
        return toDto(saved);
    }

    @Transactional
    public AssetResponseDto update(Long id, AssetRequestDto req, User actor, String ipAddress) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Activo no encontrado con id: " + id));

        String normalizedName = req.name().trim();
        assetRepository.findByName(normalizedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Ya existe otro activo con el nombre: " + normalizedName);
                });

        asset.setName(normalizedName);
        asset.setType(req.type().trim());
        asset.setEnvironment(req.environment());
        asset.setManager(req.manager().trim());
        asset.setStatus(req.status() != null ? req.status() : asset.getStatus());
        asset.setDescription(req.description());
        asset.setProvider(resolveProvider(req.providerId()));

        Asset saved = assetRepository.save(asset);
        auditLogService.record(
                actor,
                "UPDATE",
                "ASSET",
                String.valueOf(saved.getId()),
                "Actualización de activo '" + saved.getName() + "'",
                ipAddress
        );
        return toDto(saved);
    }

    private TicProvider resolveProvider(Long providerId) {
        if (providerId == null) {
            return null;
        }
        return ticProviderRepository.findById(providerId)
                .orElseThrow(() -> new NoSuchElementException("Proveedor TIC no encontrado con id: " + providerId));
    }

    private AssetResponseDto toDto(Asset asset) {
        TicProvider provider = asset.getProvider();
        return new AssetResponseDto(
                asset.getId(),
                asset.getName(),
                asset.getType(),
                asset.getEnvironment(),
                asset.getManager(),
                asset.getStatus(),
                provider != null ? provider.getId() : null,
                provider != null ? provider.getName() : null,
                asset.getDescription(),
                asset.getCreatedAt()
        );
    }
}
