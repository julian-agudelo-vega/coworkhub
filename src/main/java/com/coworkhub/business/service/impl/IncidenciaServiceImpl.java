package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.IncidenciaRequest;
import com.coworkhub.business.dto.IncidenciaResponse;
import com.coworkhub.business.dto.IncidenciaResumenResponse;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.IncidenciaService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Incident;
import com.coworkhub.persistence.entity.IncidentType;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.IncidentRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class IncidenciaServiceImpl implements IncidenciaService {

    private final IncidentRepository incidentRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final Clock clock;

    public IncidenciaServiceImpl(IncidentRepository incidentRepository, BookingRepository bookingRepository,
                                 RoomRepository roomRepository, Clock clock) {
        this.incidentRepository = incidentRepository;
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public IncidenciaResponse reportar(Long reservaId, IncidenciaRequest request) {
        Booking booking = bookingRepository.findById(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException("La reserva", reservaId));
        // EX-01: solo sobre reservas CONFIRMED o COMPLETED
        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BusinessRuleException(BusinessRules.EX_01,
                    "Solo se reporta una incidencia sobre una reserva CONFIRMED o COMPLETED");
        }
        // EX-02: una sola incidencia por reserva
        if (incidentRepository.existsByBooking_Id(reservaId)) {
            throw duplicated();
        }
        Incident incident = new Incident(booking, request.tipo(), request.descripcion().trim(),
                LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        try {
            return IncidenciaResponse.from(incidentRepository.saveAndFlush(incident));
        } catch (DataIntegrityViolationException e) {
            // Respaldo de EX-02: la restricción única de booking_id en la base
            throw duplicated();
        }
    }

    @Override
    public List<IncidenciaResponse> listarPorSala(Long salaId) {
        validateRoom(salaId);
        return incidentRepository.findByBooking_Room_IdOrderByCreatedAtAsc(salaId).stream()
                .map(IncidenciaResponse::from)
                .toList();
    }

    @Override
    public IncidenciaResumenResponse resumenPorSala(Long salaId) {
        validateRoom(salaId);
        Map<IncidentType, Long> porTipo = new LinkedHashMap<>();
        incidentRepository.countByTypeForRoom(salaId)
                .forEach(count -> porTipo.put(count.getType(), count.getTotal()));
        long total = porTipo.values().stream().mapToLong(Long::longValue).sum();
        return new IncidenciaResumenResponse(salaId, total, porTipo);
    }

    private void validateRoom(Long salaId) {
        if (!roomRepository.existsById(salaId)) {
            throw new ResourceNotFoundException("La sala", salaId);
        }
    }

    private static BusinessRuleException duplicated() {
        return new BusinessRuleException(BusinessRules.EX_02, "La reserva ya tiene una incidencia reportada");
    }
}
