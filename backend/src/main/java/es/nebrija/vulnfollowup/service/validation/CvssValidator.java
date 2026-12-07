package es.nebrija.vulnfollowup.service.validation;

import es.nebrija.vulnfollowup.model.enums.CvssVersion;
import es.nebrija.vulnfollowup.model.enums.Severity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validador estricto de métricas Base CVSS v3.1 y v4.0 según especificación FIRST.org.
 * Comprueba versión, sintaxis completa del vector Base, prefijo coherente,
 * rango numérico [0.0, 10.0] con máximo 1 decimal y correspondencia con Severity.
 */
@Component
public class CvssValidator {

    private static final BigDecimal MAX_SCORE = new BigDecimal("10.0");

    private static final Pattern CVSS_31_VECTOR = Pattern.compile(
            "^CVSS:3\\.1/AV:[NALP]/AC:[LH]/PR:[NLH]/UI:[NR]/S:[UC]/C:[NLH]/I:[NLH]/A:[NLH]$"
    );

    private static final Pattern CVSS_40_VECTOR = Pattern.compile(
            "^CVSS:4\\.0/AV:[NALP]/AC:[LH]/AT:[NP]/PR:[NLH]/UI:[NPA]/VC:[HLN]/VI:[HLN]/VA:[HLN]/SC:[HLN]/SI:[HLN]/SA:[HLN]$"
    );

    public List<String> validate(String versionRaw, String vectorString, BigDecimal baseScore, String severityRaw) {
        List<String> errors = new ArrayList<>();

        CvssVersion version = null;
        if (versionRaw == null || versionRaw.isBlank()) {
            errors.add("La versión CVSS es obligatoria (3.1 o 4.0)");
        } else {
            try {
                version = CvssVersion.fromString(versionRaw.trim());
            } catch (IllegalArgumentException ex) {
                errors.add("Versión CVSS no soportada: '" + versionRaw + "' (solo se permite 3.1 o 4.0)");
            }
        }

        if (vectorString == null || vectorString.isBlank()) {
            errors.add("El vector CVSS es obligatorio");
        } else if (version != null) {
            String trimmedVector = vectorString.trim();
            String expectedPrefix = "CVSS:" + version.getVersionString() + "/";
            if (!trimmedVector.startsWith(expectedPrefix)) {
                errors.add("El vector '" + trimmedVector + "' no coincide con la versión CVSS " + version.getVersionString());
            } else {
                Pattern pattern = (version == CvssVersion.V3_1) ? CVSS_31_VECTOR : CVSS_40_VECTOR;
                if (!pattern.matcher(trimmedVector).matches()) {
                    errors.add("El vector '" + trimmedVector + "' no cumple la sintaxis oficial Base de CVSS " + version.getVersionString());
                }
            }
        }

        boolean validScore = false;
        if (baseScore == null) {
            errors.add("La puntuación base_score es obligatoria");
        } else if (baseScore.compareTo(BigDecimal.ZERO) < 0 || baseScore.compareTo(MAX_SCORE) > 0) {
            errors.add("base_score fuera de rango [0.0, 10.0]: " + baseScore);
        } else if (baseScore.scale() > 1) {
            errors.add("base_score solo admite 1 decimal (DECIMAL(3,1)): " + baseScore);
        } else {
            validScore = true;
        }

        Severity severity = null;
        if (severityRaw == null || severityRaw.isBlank()) {
            errors.add("La severidad cualitativa es obligatoria");
        } else {
            try {
                severity = Severity.valueOf(severityRaw.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                errors.add("Severidad CVSS no válida: '" + severityRaw + "'");
            }
        }

        if (validScore && severity != null) {
            Severity expected = expectedSeverityForScore(baseScore);
            if (severity != expected) {
                errors.add("Incoherencia CVSS: para base_score=" + baseScore
                        + " la severidad esperada es " + expected + ", pero se recibió " + severity);
            }
        }

        return errors;
    }

    public Severity expectedSeverityForScore(BigDecimal score) {
        if (score.compareTo(BigDecimal.ZERO) == 0) {
            return Severity.NINGUNA;
        }
        if (score.compareTo(new BigDecimal("3.9")) <= 0) {
            return Severity.BAJA;
        }
        if (score.compareTo(new BigDecimal("6.9")) <= 0) {
            return Severity.MEDIA;
        }
        if (score.compareTo(new BigDecimal("8.9")) <= 0) {
            return Severity.ALTA;
        }
        return Severity.CRITICA;
    }
}
