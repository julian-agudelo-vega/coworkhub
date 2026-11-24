package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.SalaRequest;
import com.coworkhub.business.dto.SalaResponse;
import com.coworkhub.business.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    /** Lista las salas; acepta ?sedeId= para filtrar por sede. */
    @GetMapping
    public List<SalaResponse> listar(@RequestParam(required = false) Long sedeId) {
        return salaService.listar(sedeId);
    }

    @GetMapping("/{id}")
    public SalaResponse obtener(@PathVariable Long id) {
        return salaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaResponse crear(@Valid @RequestBody SalaRequest request) {
        return salaService.crear(request);
    }

    @PutMapping("/{id}")
    public SalaResponse actualizar(@PathVariable Long id, @Valid @RequestBody SalaRequest request) {
        return salaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        salaService.eliminar(id);
    }
}
