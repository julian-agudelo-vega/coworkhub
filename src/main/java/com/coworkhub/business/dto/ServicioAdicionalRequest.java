package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServicioAdicionalRequest(
        @Schema(example = "Almuerzo ejecutivo")
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        @Schema(example = "18000")
        @NotNull(message = "El precio unitario es obligatorio") @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal precioUnitario) {
}
