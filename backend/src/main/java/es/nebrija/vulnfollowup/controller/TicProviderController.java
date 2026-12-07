package es.nebrija.vulnfollowup.controller;

import es.nebrija.vulnfollowup.dto.provider.ProviderReportDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderRequestDto;
import es.nebrija.vulnfollowup.dto.provider.ProviderResponseDto;
import es.nebrija.vulnfollowup.service.TicProviderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
public class TicProviderController {

    private final TicProviderService providerService;

    public TicProviderController(TicProviderService providerService) {
        this.providerService = providerService;
    }

    @GetMapping
    public List<ProviderResponseDto> listProviders() {
        return providerService.findAllProviders();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProviderResponseDto> createProvider(@Valid @RequestBody ProviderRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(providerService.createProvider(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProviderResponseDto updateProvider(@PathVariable Long id,
                                              @Valid @RequestBody ProviderRequestDto request) {
        return providerService.updateProvider(id, request);
    }

    @GetMapping("/{id}/report")
    public ProviderReportDto providerReport(@PathVariable Long id) {
        return providerService.getProviderReport(id);
    }
}
