package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.EquipamientoRequest;
import com.coworkhub.business.dto.EquipamientoResponse;
import com.coworkhub.business.service.EquipamientoService;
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
@Tag(name = "Equipamiento", description = "Equipamiento de las salas (RF-01). Leer: autenticado. Escribir: ADMIN.")
@RequestMapping("/api/equipamientos")
public class EquipamientoController {

    private final EquipamientoService equipamientoService;

    public EquipamientoController(EquipamientoService equipamientoService) {
        this.equipamientoService = equipamientoService;
    }

    @Operation(summary = "Lista el equipamiento")
    @GetMapping
    public List<EquipamientoResponse> listar() {
        return equipamientoService.listar();
    }

    @Operation(summary = "Consulta el equipamiento por id")
    @GetMapping("/{id}")
    public EquipamientoResponse obtener(@PathVariable Long id) {
        return equipamientoService.obtener(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea el equipamiento (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipamientoResponse crear(@Valid @RequestBody EquipamientoRequest request) {
        return equipamientoService.crear(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza el equipamiento (ADMIN)")
    @PutMapping("/{id}")
    public EquipamientoResponse actualizar(@PathVariable Long id, @Valid @RequestBody EquipamientoRequest request) {
        return equipamientoService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina el equipamiento (ADMIN). RN-12: no se elimina si está en uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        equipamientoService.eliminar(id);
    }
}
