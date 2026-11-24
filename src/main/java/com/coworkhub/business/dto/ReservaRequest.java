package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Crea una reserva. Un MEMBER puede omitir miembroId: se usa el suyo.
 */
public record ReservaRequest(
        @Schema(example = "3")
        Long miembroId,
        @Schema(example = "1")
        @NotNull(message = "La sala es obligatoria") Long salaId,
        @Schema(example = "2030-06-05T10:00:00")
        @NotNull(message = "La fecha y hora de inicio es obligatoria") LocalDateTime inicio,
        @Schema(example = "2030-06-05T12:00:00")
        @NotNull(message = "La fecha y hora de fin es obligatoria") LocalDateTime fin,
        @Schema(example = "5")
        @NotNull(message = "El número de asistentes es obligatorio") @Min(value = 1, message = "Debe haber al menos 1 asistente") Integer asistentes,
        List<@Valid ServicioItemRequest> servicios) {

    public List<ServicioItemRequest> serviciosOrEmpty() {
        return servicios == null ? List.of() : servicios;
    }

    public ReservaRequest withMiembroId(Long id) {
        return new ReservaRequest(id, salaId, inicio, fin, asistentes, servicios);
    }
}
