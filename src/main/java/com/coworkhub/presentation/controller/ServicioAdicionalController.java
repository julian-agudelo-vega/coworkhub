package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ServicioAdicionalRequest;
import com.coworkhub.business.dto.ServicioAdicionalResponse;
import com.coworkhub.business.service.ServicioAdicionalService;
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
@Tag(name = "Servicios adicionales", description = "Servicios que se agregan a las reservas (RF-01). Leer: autenticado. Escribir: ADMIN.")
@RequestMapping("/api/servicios-adicionales")
public class ServicioAdicionalController {

    private final ServicioAdicionalService servicioAdicionalService;

    public ServicioAdicionalController(ServicioAdicionalService servicioAdicionalService) {
        this.servicioAdicionalService = servicioAdicionalService;
    }

    @Operation(summary = "Lista los servicios adicionales")
    @GetMapping
    public List<ServicioAdicionalResponse> listar() {
        return servicioAdicionalService.listar();
    }

    @Operation(summary = "Consulta el servicio por id")
    @GetMapping("/{id}")
    public ServicioAdicionalResponse obtener(@PathVariable Long id) {
        return servicioAdicionalService.obtener(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea el servicio (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicioAdicionalResponse crear(@Valid @RequestBody ServicioAdicionalRequest request) {
        return servicioAdicionalService.crear(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza el servicio (ADMIN)")
    @PutMapping("/{id}")
    public ServicioAdicionalResponse actualizar(@PathVariable Long id, @Valid @RequestBody ServicioAdicionalRequest request) {
        return servicioAdicionalService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina el servicio (ADMIN). RN-12: no se elimina si está en uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        servicioAdicionalService.eliminar(id);
    }
}
