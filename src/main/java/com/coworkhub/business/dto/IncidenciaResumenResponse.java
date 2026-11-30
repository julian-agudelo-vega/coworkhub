package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.IncidentType;

import java.util.Map;

/** Total de incidencias de una sala y cuántas hay de cada tipo (solo los tipos con incidencias). */
public record IncidenciaResumenResponse(Long salaId, long total, Map<IncidentType, Long> porTipo) {
}
