package com.coworkhub.business.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ServicioItemRequest(
        @Schema(example = "1")
        @NotNull(message = "El servicio es obligatorio") Long servicioId,
        @Schema(example = "5")
        @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad mínima es 1") @Max(100) Integer cantidad) {
}
