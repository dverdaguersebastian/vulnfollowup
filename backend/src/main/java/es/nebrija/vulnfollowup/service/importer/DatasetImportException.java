package es.nebrija.vulnfollowup.service.importer;

import java.util.Collections;
import java.util.List;

/**
 * Excepción unchecked lanzada cuando falla la validación o persistencia durante
 * una importación JSON, provocando rollback completo de la transacción.
 */
public class DatasetImportException extends RuntimeException {

    private final List<String> errors;

    public DatasetImportException(String message, List<String> errors) {
        super(message + " -> " + String.join(" | ", errors));
        this.errors = errors == null ? List.of() : Collections.unmodifiableList(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
