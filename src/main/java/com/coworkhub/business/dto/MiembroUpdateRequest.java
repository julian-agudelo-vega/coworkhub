package com.coworkhub.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Actualiza nombre, email y plan. */
public record MiembroUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombreCompleto,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") @Size(max = 120) String email,
        @NotNull(message = "El plan es obligatorio") Long planId) {
}
