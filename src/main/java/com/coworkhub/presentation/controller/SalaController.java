package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.SalaRequest;
import com.coworkhub.business.dto.SalaResponse;
import com.coworkhub.business.service.SalaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Salas", description = "Salas con su equipamiento (RF-01). Leer: autenticado. Crear, modificar y eliminar: ADMIN.")
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    /** Lista las salas; acepta ?sedeId= para filtrar por sede. */
    @Operation(summary = "Lista las salas (acepta ?sedeId=)")
    @GetMapping
    public List<SalaResponse> listar(@RequestParam(required = false) Long sedeId) {
        return salaService.listar(sedeId);
    }

    @Operation(summary = "Consulta la sala por id")
    @GetMapping("/{id}")
    public SalaResponse obtener(@PathVariable Long id) {
        return salaService.obtener(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea la sala (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaResponse crear(@Valid @RequestBody SalaRequest request) {
        return salaService.crear(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza la sala (ADMIN)")
    @PutMapping("/{id}")
    public SalaResponse actualizar(@PathVariable Long id, @Valid @RequestBody SalaRequest request) {
        return salaService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina la sala (ADMIN). RN-12: no se elimina si está en uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        salaService.eliminar(id);
    }
}
