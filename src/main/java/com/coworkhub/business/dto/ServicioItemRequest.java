package com.coworkhub.business.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ServicioItemRequest(
        @NotNull(message = "El servicio es obligatorio") Long servicioId,
        @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad mínima es 1") @Max(100) Integer cantidad) {
}
