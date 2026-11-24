package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.AdditionalService;

import java.math.BigDecimal;

public record ServicioAdicionalResponse(Long id, String nombre, BigDecimal precioUnitario) {

    public static ServicioAdicionalResponse from(AdditionalService service) {
        return new ServicioAdicionalResponse(service.getId(), service.getName(), service.getUnitPrice());
    }
}
