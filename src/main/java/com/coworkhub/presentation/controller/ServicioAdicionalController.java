package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ServicioAdicionalRequest;
import com.coworkhub.business.dto.ServicioAdicionalResponse;
import com.coworkhub.business.service.ServicioAdicionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/servicios-adicionales")
public class ServicioAdicionalController {

    private final ServicioAdicionalService servicioAdicionalService;

    public ServicioAdicionalController(ServicioAdicionalService servicioAdicionalService) {
        this.servicioAdicionalService = servicioAdicionalService;
    }

    @GetMapping
    public List<ServicioAdicionalResponse> listar() {
        return servicioAdicionalService.listar();
    }

    @GetMapping("/{id}")
    public ServicioAdicionalResponse obtener(@PathVariable Long id) {
        return servicioAdicionalService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicioAdicionalResponse crear(@Valid @RequestBody ServicioAdicionalRequest request) {
        return servicioAdicionalService.crear(request);
    }

    @PutMapping("/{id}")
    public ServicioAdicionalResponse actualizar(@PathVariable Long id, @Valid @RequestBody ServicioAdicionalRequest request) {
        return servicioAdicionalService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        servicioAdicionalService.eliminar(id);
    }
}
