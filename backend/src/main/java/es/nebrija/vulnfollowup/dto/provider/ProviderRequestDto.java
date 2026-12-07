package es.nebrija.vulnfollowup.dto.provider;

import es.nebrija.vulnfollowup.model.enums.Criticality;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProviderRequestDto(
        @NotBlank(message = "El nombre del proveedor es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String name,

        @NotBlank(message = "El servicio prestado es obligatorio")
        @Size(max = 150, message = "El servicio prestado no puede superar los 150 caracteres")
        String serviceProvided,

        @NotNull(message = "La criticidad DORA es obligatoria")
        Criticality criticality,

        @Size(max = 50, message = "La referencia contractual no puede superar los 50 caracteres")
        String contractRef,

        LocalDate contractStartDate,

        @NotNull(message = "La fecha de revisión contractual es obligatoria")
        LocalDate contractReviewDate,

        @Size(max = 100, message = "El nombre de contacto no puede superar los 100 caracteres")
        String contactName,

        @Email(message = "El correo de contacto no tiene un formato válido")
        @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
        String contactEmail,

        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
        String contactPhone,

        Boolean isActive
) {
}
