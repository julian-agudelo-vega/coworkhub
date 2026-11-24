package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.SalaResponse;
import com.coworkhub.business.service.DisponibilidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "Disponibilidad", description = "Salas libres de una sede (RF-03).")
@RequestMapping("/api/disponibilidad")
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    public DisponibilidadController(DisponibilidadService disponibilidadService) {
        this.disponibilidadService = disponibilidadService;
    }

    @Operation(summary = "Salas libres", description = "Salas activas de la sede sin reservas PENDING/CONFIRMED en el rango. Filtros opcionales: capacidadMinima y equipamientoIds (la sala debe tenerlos todos). Acceso: autenticado.")
    @GetMapping
    public List<SalaResponse> salasLibres(
            @RequestParam Long sedeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam String horaInicio,
            @RequestParam String horaFin,
            @RequestParam(required = false) Integer capacidadMinima,
            @RequestParam(required = false) List<Long> equipamientoIds) {
        return disponibilidadService.salasLibres(sedeId, fecha,
                RequestParams.time("horaInicio", horaInicio), RequestParams.time("horaFin", horaFin),
                capacidadMinima, equipamientoIds);
    }
}
