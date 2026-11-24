package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Actualiza nombre, email y plan. */
public record MiembroUpdateRequest(
        @Schema(example = "Valentina Ortiz Rey")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombreCompleto,
        @Schema(example = "valentina.ortiz@correo.com")
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") @Size(max = 120) String email,
        @Schema(example = "3")
        @NotNull(message = "El plan es obligatorio") Long planId) {
}
