package es.nebrija.vulnfollowup.web.controller;

import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Environment;
import es.nebrija.vulnfollowup.repository.UserRepository;
import es.nebrija.vulnfollowup.service.AssetService;
import es.nebrija.vulnfollowup.web.dto.AssetRequestDto;
import es.nebrija.vulnfollowup.web.dto.AssetResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controlador REST para la gestión de activos tecnológicos (/api/assets).
 */
@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;
    private final UserRepository userRepository;

    public AssetController(AssetService assetService, UserRepository userRepository) {
        this.assetService = assetService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<AssetResponseDto>> listAssets(
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) Long providerId) {
        return ResponseEntity.ok(assetService.findAll(environment, status, providerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponseDto> getAsset(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.findById(id));
    }

    @PostMapping
    public ResponseEntity<AssetResponseDto> createAsset(@Valid @RequestBody AssetRequestDto request,
                                                        Authentication authentication,
                                                        HttpServletRequest httpRequest) {
        User actor = resolveActor(authentication);
        AssetResponseDto created = assetService.create(request, actor, httpRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponseDto> updateAsset(@PathVariable Long id,
                                                        @Valid @RequestBody AssetRequestDto request,
                                                        Authentication authentication,
                                                        HttpServletRequest httpRequest) {
        User actor = resolveActor(authentication);
        return ResponseEntity.ok(assetService.update(id, request, actor, httpRequest.getRemoteAddr()));
    }

    private User resolveActor(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Usuario autenticado no encontrado"));
    }
}
