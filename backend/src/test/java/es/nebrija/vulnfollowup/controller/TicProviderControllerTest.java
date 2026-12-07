package es.nebrija.vulnfollowup.controller;

import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.TicProvider;
import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.model.entity.Vulnerability;
import es.nebrija.vulnfollowup.model.enums.AssetStatus;
import es.nebrija.vulnfollowup.model.enums.Criticality;
import es.nebrija.vulnfollowup.model.enums.CvssVersion;
import es.nebrija.vulnfollowup.model.enums.Environment;
import es.nebrija.vulnfollowup.model.enums.Role;
import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import es.nebrija.vulnfollowup.repository.AssetRepository;
import es.nebrija.vulnfollowup.repository.TicProviderRepository;
import es.nebrija.vulnfollowup.repository.UserRepository;
import es.nebrija.vulnfollowup.repository.VulnerabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicProviderRepository providerRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private VulnerabilityRepository vulnerabilityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private TicProvider criticalProvider;
    private TicProvider safeProvider;

    @BeforeEach
    void setUp() {
        userRepository.save(new User("adm", passwordEncoder.encode("Secret123!"), "Admin", "adm@vfu.local", Role.ADMIN));
        userRepository.save(new User("ana", passwordEncoder.encode("Secret123!"), "Analyst", "ana@vfu.local", Role.ANALYST));
        userRepository.save(new User("vwr", passwordEncoder.encode("Secret123!"), "Viewer", "vwr@vfu.local", Role.VIEWER));

        criticalProvider = providerRepository.save(new TicProvider(
                "CloudShield Iberia", "WAF Financiero", Criticality.CRITICA, LocalDate.now().plusMonths(3)));
        safeProvider = providerRepository.save(new TicProvider(
                "FinData Backup", "Backups", Criticality.MEDIA, LocalDate.now().plusMonths(6)));

        Asset api = new Asset("API Pagos", "API", Environment.PRODUCCION, "Ana", AssetStatus.ACTIVO);
        api.setProvider(criticalProvider);
        api = assetRepository.save(api);

        Vulnerability openCritical = new Vulnerability(
                "CVE-2024-3094", "XZ Utils", "Backdoor", VulnerabilityStatus.ABIERTA, LocalDate.now().minusDays(2));
        openCritical.setTargetResolutionDate(LocalDate.of(2026, 12, 20));
        openCritical.addAsset(api);
        openCritical.addCvssAssessment(new CvssAssessment(
                CvssVersion.V3_1, "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H", new BigDecimal("10.0"), Severity.CRITICA));
        vulnerabilityRepository.save(openCritical);

        Vulnerability closed = new Vulnerability(
                "CVE-2023-38545", "curl SOCKS5", "Closed", VulnerabilityStatus.CERRADA, LocalDate.now().minusDays(20));
        closed.addAsset(api);
        closed.addCvssAssessment(new CvssAssessment(
                CvssVersion.V3_1, "CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:H/A:H", new BigDecimal("8.1"), Severity.ALTA));
        vulnerabilityRepository.save(closed);
    }

    @Test
    @DisplayName("GET /api/providers requiere autenticación (401) y permite lectura a VIEWER con activos y estado DORA")
    void listProvidersEnforcesAuthAndReturnsAssetsAndDoraStatus() throws Exception {
        mockMvc.perform(get("/api/providers"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/providers").with(httpBasic("vwr", "Secret123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("CloudShield Iberia")))
                .andExpect(jsonPath("$[0].doraStatus", is("EN_RIESGO")))
                .andExpect(jsonPath("$[0].assets", hasSize(1)))
                .andExpect(jsonPath("$[0].assets[0].name", is("API Pagos")))
                .andExpect(jsonPath("$[1].doraStatus", is("CONFORME")));
    }

    @Test
    @DisplayName("GET /api/providers/{id}/report lista vulnerabilidades pendientes con severidad y fecha objetivo")
    void providerReportListsPendingVulnerabilities() throws Exception {
        mockMvc.perform(get("/api/providers/{id}/report", criticalProvider.getId())
                        .with(httpBasic("ana", "Secret123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doraStatus", is("EN_RIESGO")))
                .andExpect(jsonPath("$.pendingVulnerabilities", hasSize(1)))
                .andExpect(jsonPath("$.pendingVulnerabilities[0].cveId", is("CVE-2024-3094")))
                .andExpect(jsonPath("$.pendingVulnerabilities[0].severity", is("CRITICA")))
                .andExpect(jsonPath("$.pendingVulnerabilities[0].targetResolutionDate", is("2026-12-20")));
    }

    @Test
    @DisplayName("POST y PUT /api/providers restringidos exclusivamente a ADMIN (403 para ANALYST y VIEWER)")
    void writeEndpointsAreAdminOnly() throws Exception {
        String payload = """
                {
                  "name": "NetGuard Europa",
                  "serviceProvided": "SOC Gestionado",
                  "criticality": "ALTA",
                  "contractRef": "CT-2026-99",
                  "contractReviewDate": "2027-06-30"
                }
                """;

        mockMvc.perform(post("/api/providers")
                        .with(httpBasic("ana", "Secret123!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/providers/{id}", safeProvider.getId())
                        .with(httpBasic("vwr", "Secret123!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/providers")
                        .with(httpBasic("adm", "Secret123!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("NetGuard Europa")))
                .andExpect(jsonPath("$.doraStatus", is("CONFORME")));

        mockMvc.perform(put("/api/providers/{id}", safeProvider.getId())
                        .with(httpBasic("adm", "Secret123!"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "FinData Backup",
                                  "serviceProvided": "Backups DORA",
                                  "criticality": "MEDIA",
                                  "contractReviewDate": "2025-01-01"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doraStatus", is("EN_RIESGO")));
    }
}
