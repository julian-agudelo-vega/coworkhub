package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Location;

import java.time.LocalTime;

public record SedeResponse(Long id, String nombre, String ciudad, String direccion,
                           LocalTime horaApertura, LocalTime horaCierre) {

    public static SedeResponse from(Location location) {
        return new SedeResponse(location.getId(), location.getName(), location.getCity(),
                location.getAddress(), location.getOpeningTime(), location.getClosingTime());
    }
}
