package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.SalaResponse;
import com.coworkhub.business.exception.InvalidRequestException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.DisponibilidadService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DisponibilidadServiceImpl implements DisponibilidadService {

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public DisponibilidadServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository,
                                     BookingRepository bookingRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public List<SalaResponse> salasLibres(Long sedeId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                                          Integer capacidadMinima, List<Long> equipamientoIds) {
        if (!horaFin.isAfter(horaInicio)) {
            throw new InvalidRequestException("horaFin debe ser posterior a horaInicio");
        }
        Location location = locationRepository.findById(sedeId)
                .orElseThrow(() -> new ResourceNotFoundException("La sede", sedeId));
        // Fuera del horario de la sede no hay ninguna sala libre.
        if (horaInicio.isBefore(location.getOpeningTime()) || horaFin.isAfter(location.getClosingTime())) {
            return List.of();
        }
        LocalDateTime start = fecha.atTime(horaInicio);
        LocalDateTime end = fecha.atTime(horaFin);
        int minCapacity = capacidadMinima == null ? 1 : Math.max(1, capacidadMinima);
        Set<Long> requiredEquipment = equipamientoIds == null ? Set.of() : Set.copyOf(equipamientoIds);
        Set<Long> busyRooms = bookingRepository.findBusyRoomIds(sedeId, start, end, BookingStatus.ACTIVE);

        return roomRepository.findByLocation_IdAndActiveTrueAndCapacityGreaterThanEqualOrderByIdAsc(sedeId, minCapacity)
                .stream()
                .filter(room -> !busyRooms.contains(room.getId()))
                .filter(room -> room.getEquipment().stream().map(Equipment::getId)
                        .collect(Collectors.toSet()).containsAll(requiredEquipment))
                .map(SalaResponse::from)
                .toList();
    }
}
