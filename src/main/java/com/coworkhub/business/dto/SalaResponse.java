package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record SalaResponse(Long id, String nombre, RoomType tipo, Integer capacidad, BigDecimal tarifaHora,
                           Boolean activa, Long sedeId, String sedeNombre, List<EquipamientoResponse> equipamiento) {

    public static SalaResponse from(Room room) {
        List<EquipamientoResponse> equipment = room.getEquipment().stream()
                .sorted(Comparator.comparing(Equipment::getId))
                .map(EquipamientoResponse::from)
                .toList();
        return new SalaResponse(room.getId(), room.getName(), room.getType(), room.getCapacity(),
                room.getHourlyRate(), room.isActive(), room.getLocation().getId(),
                room.getLocation().getName(), equipment);
    }
}
