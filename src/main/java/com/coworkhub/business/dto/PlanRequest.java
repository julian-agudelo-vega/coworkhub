package com.coworkhub.business.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PlanRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        @NotNull(message = "Las horas incluidas son obligatorias") @Min(0) Integer horasIncluidasMes,
        @NotNull(message = "El descuento es obligatorio") @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal descuentoExcedente,
        @NotNull(message = "El máximo de reservas activas es obligatorio") @Min(1) Integer maxReservasActivas) {
}
