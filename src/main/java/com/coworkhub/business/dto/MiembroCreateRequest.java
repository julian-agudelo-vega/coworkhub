package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registra el miembro y su cuenta (rol MEMBER) a la vez. */
public record MiembroCreateRequest(
        @Schema(example = "1098111222")
        @NotBlank(message = "El documento es obligatorio") @Size(max = 20) String documento,
        @Schema(example = "Valentina Ortiz")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombreCompleto,
        @Schema(example = "valentina.ortiz@correo.com")
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") @Size(max = 120) String email,
        @Schema(example = "2")
        @NotNull(message = "El plan es obligatorio") Long planId,
        @NotBlank(message = "El usuario es obligatorio") @Size(min = 3, max = 50)
        @Schema(example = "valentina")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "El usuario solo admite letras, números, punto, guion y guion bajo") String usuario,
        @Schema(example = "Valen123*")
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres") String contrasena) {
}
