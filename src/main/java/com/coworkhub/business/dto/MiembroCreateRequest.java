package com.coworkhub.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registra el miembro y su cuenta (rol MEMBER) a la vez. */
public record MiembroCreateRequest(
        @NotBlank(message = "El documento es obligatorio") @Size(max = 20) String documento,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombreCompleto,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") @Size(max = 120) String email,
        @NotNull(message = "El plan es obligatorio") Long planId,
        @NotBlank(message = "El usuario es obligatorio") @Size(min = 3, max = 50)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "El usuario solo admite letras, números, punto, guion y guion bajo") String usuario,
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres") String contrasena) {
}
