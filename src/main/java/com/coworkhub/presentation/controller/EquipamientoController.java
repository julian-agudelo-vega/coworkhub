package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.EquipamientoRequest;
import com.coworkhub.business.dto.EquipamientoResponse;
import com.coworkhub.business.service.EquipamientoService;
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
@RequestMapping("/api/equipamientos")
public class EquipamientoController {

    private final EquipamientoService equipamientoService;

    public EquipamientoController(EquipamientoService equipamientoService) {
        this.equipamientoService = equipamientoService;
    }

    @GetMapping
    public List<EquipamientoResponse> listar() {
        return equipamientoService.listar();
    }

    @GetMapping("/{id}")
    public EquipamientoResponse obtener(@PathVariable Long id) {
        return equipamientoService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipamientoResponse crear(@Valid @RequestBody EquipamientoRequest request) {
        return equipamientoService.crear(request);
    }

    @PutMapping("/{id}")
    public EquipamientoResponse actualizar(@PathVariable Long id, @Valid @RequestBody EquipamientoRequest request) {
        return equipamientoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        equipamientoService.eliminar(id);
    }
}
