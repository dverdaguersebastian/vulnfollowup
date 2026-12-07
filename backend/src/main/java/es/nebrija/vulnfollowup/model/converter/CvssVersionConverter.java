package es.nebrija.vulnfollowup.model.converter;

import es.nebrija.vulnfollowup.model.enums.CvssVersion;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Conversor JPA automático entre el enum CvssVersion y su representación
 * textual en base de datos ('3.1' / '4.0'), respetando la restricción CHECK SQL.
 */
@Converter(autoApply = true)
public class CvssVersionConverter implements AttributeConverter<CvssVersion, String> {

    @Override
    public String convertToDatabaseColumn(CvssVersion attribute) {
        return attribute == null ? null : attribute.getVersionString();
    }

    @Override
    public CvssVersion convertToEntityAttribute(String dbData) {
        return dbData == null ? null : CvssVersion.fromString(dbData);
    }
}
