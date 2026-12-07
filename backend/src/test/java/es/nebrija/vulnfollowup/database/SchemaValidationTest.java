package es.nebrija.vulnfollowup.database;

import es.nebrija.vulnfollowup.model.entity.Asset;
import es.nebrija.vulnfollowup.model.entity.CvssAssessment;
import es.nebrija.vulnfollowup.model.entity.RemediationComment;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que database/schema.sql coincide exactamente con las entidades JPA
 * bajo hibernate.ddl-auto=validate y que el mapeo ORM (incluidos converters y enums)
 * persiste correctamente sobre las tablas creadas por el DDL oficial.
 */
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:schema_validate_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL;DATABASE_TO_LOWER=TRUE",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:../database/schema.sql",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.defer-datasource-initialization=false"
})
@ActiveProfiles("test")
class SchemaValidationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicProviderRepository ticProviderRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private VulnerabilityRepository vulnerabilityRepository;

    @Test
    @DisplayName("schema.sql debe validarse con ddl-auto=validate y soportar persistencia de entidades JPA")
    void schemaSqlShouldMatchJpaEntitiesUnderValidateMode() {
        User user = userRepository.save(new User(
                "schema_analyst",
                "$2a$10$48aSwVyb65TYQOgKLN44guFbReRQ2UuHMvkpBN.qHIGA6Oku/UCxa",
                "Analista Schema",
                "schema@vulnfollowup.local",
                Role.ANALYST
        ));

        TicProvider provider = ticProviderRepository.save(new TicProvider(
                "Proveedor Schema S.L.",
                "Cloud",
                Criticality.ALTA,
                LocalDate.of(2026, 12, 31)
        ));

        Asset asset = new Asset("Activo Schema", "API", Environment.PRODUCCION, "Ana López", AssetStatus.ACTIVO);
        asset.setProvider(provider);
        asset = assetRepository.save(asset);

        Vulnerability vuln = new Vulnerability(
                "CVE-2026-0001",
                "Prueba de esquema DDL",
                "Validación completa contra schema.sql",
                VulnerabilityStatus.ABIERTA,
                LocalDate.of(2026, 11, 1)
        );
        vuln.setAssignedTo(user);
        vuln.addAsset(asset);
        vuln.addCvssAssessment(new CvssAssessment(
                CvssVersion.V4_0,
                "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:N/VA:N/SC:N/SI:N/SA:N",
                new BigDecimal("8.7"),
                Severity.ALTA
        ));
        vuln.addRemediationComment(new RemediationComment(
                "Alta inicial verificada",
                VulnerabilityStatus.ABIERTA,
                VulnerabilityStatus.PENDIENTE_REMEDIACION,
                user
        ));

        Vulnerability saved = vulnerabilityRepository.save(vuln);
        entityManager.flush();
        entityManager.clear();

        Vulnerability reloaded = vulnerabilityRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getCvssAssessments()).hasSize(1);
        assertThat(reloaded.getCvssAssessments().get(0).getVersion()).isEqualTo(CvssVersion.V4_0);
        assertThat(reloaded.getCvssAssessments().get(0).getIsCurrent()).isTrue();
        assertThat(reloaded.getRemediationComments()).hasSize(1);
        assertThat(reloaded.getRemediationComments().get(0).getNewStatus())
                .isEqualTo(VulnerabilityStatus.PENDIENTE_REMEDIACION);
    }
}
