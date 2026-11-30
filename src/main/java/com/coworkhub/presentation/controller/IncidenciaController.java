package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.IncidenciaRequest;
import com.coworkhub.business.dto.IncidenciaResponse;
import com.coworkhub.business.dto.IncidenciaResumenResponse;
import com.coworkhub.business.service.IncidenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Incidencias", description = "Incidencias reportadas sobre las reservas (examen)")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    @Operation(summary = "Reporta una incidencia",
            description = "Solo el MEMBER dueño de la reserva. EX-01: la reserva debe estar CONFIRMED o COMPLETED. "
                    + "EX-02: una sola incidencia por reserva.")
    @PreAuthorize("hasRole('MEMBER') and @ownership.ownsBooking(#id)")
    @PostMapping("/api/reservas/{id}/incidencia")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaResponse reportar(@PathVariable Long id, @Valid @RequestBody IncidenciaRequest request) {
        return incidenciaService.reportar(id, request);
    }

    @Operation(summary = "Incidencias de una sala", description = "Acceso: ADMIN, RECEPTIONIST.")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @GetMapping("/api/salas/{id}/incidencias")
    public List<IncidenciaResponse> listarPorSala(@PathVariable Long id) {
        return incidenciaService.listarPorSala(id);
    }

    @Operation(summary = "Resumen de incidencias de una sala",
            description = "Total y cantidad por tipo (solo los tipos con incidencias). Acceso: ADMIN, RECEPTIONIST.")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @GetMapping("/api/salas/{id}/incidencias/resumen")
    public IncidenciaResumenResponse resumenPorSala(@PathVariable Long id) {
        return incidenciaService.resumenPorSala(id);
    }
}
