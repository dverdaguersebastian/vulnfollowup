package es.nebrija.vulnfollowup.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.nebrija.vulnfollowup.model.enums.Role;
import es.nebrija.vulnfollowup.model.enums.Severity;
import es.nebrija.vulnfollowup.model.enums.VulnerabilityStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de integridad sobre los ficheros JSON iniciales en ../data/
 * para garantizar el cumplimiento de los apartados 3, 4 y 4.2 del enunciado.
 */
class InitialDatasetsIntegrityTest {

    private static final Pattern BCRYPT_PATTERN = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    private final ObjectMapper objectMapper = new ObjectMapper();

    private Path resolveDataDir() {
        Path direct = Path.of("..", "data").normalize();
        if (Files.isDirectory(direct)) {
            return direct;
        }
        Path fromRoot = Path.of("data").normalize();
        assertThat(Files.isDirectory(fromRoot))
                .as("Debe existir el directorio data/ con los datasets iniciales")
                .isTrue();
        return fromRoot;
    }

    @Test
    @DisplayName("Los ficheros JSON iniciales deben ser válidos, referencialmente íntegros y contener >=20 vulnerabilidades coherentes")
    void shouldValidateAllInitialDatasetsAndCvssCoherence() throws Exception {
        Path dataDir = resolveDataDir();

        JsonNode providers = objectMapper.readTree(dataDir.resolve("providers.json").toFile());
        JsonNode assets = objectMapper.readTree(dataDir.resolve("actives.json").toFile());
        JsonNode users = objectMapper.readTree(dataDir.resolve("users.json").toFile());
        JsonNode vulnerabilities = objectMapper.readTree(dataDir.resolve("vulnerabilities.json").toFile());

        assertThat(providers.isArray()).isTrue();
        assertThat(assets.isArray()).isTrue();
        assertThat(users.isArray()).isTrue();
        assertThat(vulnerabilities.isArray()).isTrue();

        Set<Long> providerIds = new HashSet<>();
        for (JsonNode p : providers) {
            long id = p.get("id").asLong();
            assertThat(providerIds.add(id)).as("ID de proveedor duplicado: " + id).isTrue();
        }

        Set<Long> assetIds = new HashSet<>();
        for (JsonNode a : assets) {
            long id = a.get("id").asLong();
            assertThat(assetIds.add(id)).as("ID de activo duplicado: " + id).isTrue();
            JsonNode providerIdNode = a.get("provider_id");
            if (providerIdNode != null && !providerIdNode.isNull()) {
                assertThat(providerIds)
                        .as("El activo %s apunta a un provider_id inexistente: %s", id, providerIdNode.asLong())
                        .contains(providerIdNode.asLong());
            }
        }

        // Usuarios: deben existir los 3 roles obligatorios con hash BCrypt real (nunca texto plano)
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        Map<String, String> expectedDemoPasswords = Map.of(
                "admin_demo", "Admin1234!",
                "analyst_demo", "Analyst1234!",
                "viewer_demo", "Viewer1234!"
        );

        Set<Role> foundRoles = new HashSet<>();
        for (JsonNode u : users) {
            String username = u.get("username").asText();
            Role role = Role.valueOf(u.get("role").asText());
            foundRoles.add(role);
            String passwordHash = u.get("password_hash").asText();
            assertThat(BCRYPT_PATTERN.matcher(passwordHash).matches())
                    .as("La contraseña del usuario %s debe usar formato hash BCrypt", username)
                    .isTrue();
            if (expectedDemoPasswords.containsKey(username)) {
                assertThat(passwordEncoder.matches(expectedDemoPasswords.get(username), passwordHash))
                        .as("El hash BCrypt de %s debe corresponder a su contraseña de demostración", username)
                        .isTrue();
            }
        }
        assertThat(foundRoles).containsExactlyInAnyOrder(Role.ADMIN, Role.ANALYST, Role.VIEWER);

        // Vulnerabilidades: mínimo 20 registros, sin CVE duplicados, activos válidos y coherencia CVSS estricta
        assertThat(vulnerabilities.size())
                .as("El enunciado exige al menos 20 vulnerabilidades en vulnerabilities.json")
                .isGreaterThanOrEqualTo(20);

        Set<String> cveIds = new HashSet<>();
        for (JsonNode v : vulnerabilities) {
            String cveId = v.get("cve_id").asText();
            assertThat(cveId).isNotBlank();
            assertThat(cveIds.add(cveId)).as("CVE duplicado: " + cveId).isTrue();

            VulnerabilityStatus.valueOf(v.get("status").asText());

            JsonNode affectedAssets = v.get("affected_assets");
            assertThat(affectedAssets.isArray() && !affectedAssets.isEmpty())
                    .as("La vulnerabilidad %s debe asociarse al menos a un activo", cveId)
                    .isTrue();
            for (JsonNode assetRef : affectedAssets) {
                assertThat(assetIds)
                        .as("La vulnerabilidad %s referencia un activo inexistente: %s", cveId, assetRef.asLong())
                        .contains(assetRef.asLong());
            }

            JsonNode cvss = v.get("cvss");
            String version = cvss.get("version").asText();
            String vector = cvss.get("vector_string").asText();
            double score = cvss.get("base_score").asDouble();
            Severity severity = Severity.valueOf(cvss.get("severity").asText());

            assertThat(version).isIn("3.1", "4.0");
            assertThat(vector)
                    .as("El vector de %s debe coincidir con su versión CVSS %s", cveId, version)
                    .startsWith("CVSS:" + version + "/");
            assertThat(score).isBetween(0.0, 10.0);

            Severity expectedSeverity = expectedSeverityForScore(score);
            assertThat(severity)
                    .as("La severidad de %s (score %.1f) debe ser %s", cveId, score, expectedSeverity)
                    .isEqualTo(expectedSeverity);
        }
    }

    private static Severity expectedSeverityForScore(double score) {
        if (score == 0.0) {
            return Severity.NINGUNA;
        }
        if (score <= 3.9) {
            return Severity.BAJA;
        }
        if (score <= 6.9) {
            return Severity.MEDIA;
        }
        if (score <= 8.9) {
            return Severity.ALTA;
        }
        return Severity.CRITICA;
    }
}
