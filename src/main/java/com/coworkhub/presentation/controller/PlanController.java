package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.PlanRequest;
import com.coworkhub.business.dto.PlanResponse;
import com.coworkhub.business.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Planes", description = "Planes de membresía (RF-01). Leer: autenticado. Escribir: ADMIN.")
@RequestMapping("/api/planes")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @Operation(summary = "Lista los planes")
    @GetMapping
    public List<PlanResponse> listar() {
        return planService.listar();
    }

    @Operation(summary = "Consulta el plan por id")
    @GetMapping("/{id}")
    public PlanResponse obtener(@PathVariable Long id) {
        return planService.obtener(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea el plan (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse crear(@Valid @RequestBody PlanRequest request) {
        return planService.crear(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza el plan (ADMIN)")
    @PutMapping("/{id}")
    public PlanResponse actualizar(@PathVariable Long id, @Valid @RequestBody PlanRequest request) {
        return planService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina el plan (ADMIN). RN-12: no se elimina si está en uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        planService.eliminar(id);
    }
}
