package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.IncidentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidenciaRequest(
        @Schema(example = "EQUIPMENT")
        @NotNull(message = "El tipo es obligatorio") IncidentType tipo,
        @Schema(example = "El proyector no enciende")
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite hasta 500 caracteres") String descripcion) {
}
