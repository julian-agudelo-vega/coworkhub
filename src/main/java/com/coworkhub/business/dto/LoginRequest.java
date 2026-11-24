package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin")
        @NotBlank(message = "El usuario es obligatorio") String usuario,
        @Schema(example = "Admin123*")
        @NotBlank(message = "La contraseña es obligatoria") String contrasena) {
}
