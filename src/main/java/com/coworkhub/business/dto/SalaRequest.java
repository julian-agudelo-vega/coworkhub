package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.coworkhub.persistence.entity.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record SalaRequest(
        @Schema(example = "Sala Lebrija")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Schema(example = "MEETING_ROOM")
        @NotNull(message = "El tipo es obligatorio") RoomType tipo,
        @Schema(example = "8")
        @NotNull(message = "La capacidad es obligatoria") @Min(value = 1, message = "La capacidad mínima es 1") Integer capacidad,
        @Schema(example = "42000")
        @NotNull(message = "La tarifa por hora es obligatoria") @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal tarifaHora,
        @Schema(example = "true")
        @NotNull(message = "Indique si la sala está activa") Boolean activa,
        @Schema(example = "1")
        @NotNull(message = "La sede es obligatoria") Long sedeId,
        @Schema(example = "[1, 3]")
        Set<Long> equipamientoIds) {

    public Set<Long> equipamientoIdsOrEmpty() {
        return equipamientoIds == null ? Set.of() : equipamientoIds;
    }
}
