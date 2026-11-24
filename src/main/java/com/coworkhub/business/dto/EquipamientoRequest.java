package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipamientoRequest(
        @Schema(example = "Parlante Bluetooth")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre) {
}
