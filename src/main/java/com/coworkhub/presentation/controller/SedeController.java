package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.SedeRequest;
import com.coworkhub.business.dto.SedeResponse;
import com.coworkhub.business.service.SedeService;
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
@Tag(name = "Sedes", description = "Sedes del coworking (RF-01). Leer: autenticado. Crear, modificar y eliminar: ADMIN.")
@RequestMapping("/api/sedes")
public class SedeController {

    private final SedeService sedeService;

    public SedeController(SedeService sedeService) {
        this.sedeService = sedeService;
    }

    @Operation(summary = "Lista las sedes")
    @GetMapping
    public List<SedeResponse> listar() {
        return sedeService.listar();
    }

    @Operation(summary = "Consulta la sede por id")
    @GetMapping("/{id}")
    public SedeResponse obtener(@PathVariable Long id) {
        return sedeService.obtener(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea la sede (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SedeResponse crear(@Valid @RequestBody SedeRequest request) {
        return sedeService.crear(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza la sede (ADMIN)")
    @PutMapping("/{id}")
    public SedeResponse actualizar(@PathVariable Long id, @Valid @RequestBody SedeRequest request) {
        return sedeService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina la sede (ADMIN). RN-12: no se elimina si está en uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        sedeService.eliminar(id);
    }
}
