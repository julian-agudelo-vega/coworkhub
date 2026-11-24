package com.coworkhub.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipamientoRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre) {
}
