package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Equipment;

public record EquipamientoResponse(Long id, String nombre) {

    public static EquipamientoResponse from(Equipment equipment) {
        return new EquipamientoResponse(equipment.getId(), equipment.getName());
    }
}
