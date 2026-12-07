package es.nebrija.vulnfollowup.service.importer.dto;

import java.util.List;

/**
 * Informe resumen de una operación exitosa de importación JSON.
 */
public record ImportReport(
        int totalProcessed,
        int importedCount,
        int skippedDuplicates,
        List<String> warnings
) {
    public ImportReport {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }
}
