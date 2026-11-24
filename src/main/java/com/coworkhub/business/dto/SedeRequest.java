package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record SedeRequest(
        @Schema(example = "CoWorkHub Cabecera")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Schema(example = "Bucaramanga")
        @NotBlank(message = "La ciudad es obligatoria") @Size(max = 80) String ciudad,
        @Schema(example = "Carrera 33 # 48-20")
        @NotBlank(message = "La dirección es obligatoria") @Size(max = 150) String direccion,
        @Schema(example = "07:00")
        @NotNull(message = "La hora de apertura es obligatoria") LocalTime horaApertura,
        @Schema(example = "20:00")
        @NotNull(message = "La hora de cierre es obligatoria") LocalTime horaCierre) {
}
