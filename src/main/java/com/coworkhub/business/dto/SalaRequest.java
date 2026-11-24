package com.coworkhub.business.dto;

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
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotNull(message = "El tipo es obligatorio") RoomType tipo,
        @NotNull(message = "La capacidad es obligatoria") @Min(value = 1, message = "La capacidad mínima es 1") Integer capacidad,
        @NotNull(message = "La tarifa por hora es obligatoria") @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal tarifaHora,
        @NotNull(message = "Indique si la sala está activa") Boolean activa,
        @NotNull(message = "La sede es obligatoria") Long sedeId,
        Set<Long> equipamientoIds) {

    public Set<Long> equipamientoIdsOrEmpty() {
        return equipamientoIds == null ? Set.of() : equipamientoIds;
    }
}
