package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Incident;
import com.coworkhub.persistence.entity.IncidentType;

import java.time.LocalDateTime;

public record IncidenciaResponse(Long id, Long reservaId, IncidentType tipo, String descripcion, LocalDateTime fecha) {

    public static IncidenciaResponse from(Incident incident) {
        return new IncidenciaResponse(incident.getId(), incident.getBooking().getId(), incident.getType(),
                incident.getDescription(), incident.getCreatedAt());
    }
}
