package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ConsumoResponse;
import com.coworkhub.business.dto.MiembroCreateRequest;
import com.coworkhub.business.dto.MiembroResponse;
import com.coworkhub.business.dto.MiembroUpdateRequest;
import com.coworkhub.business.service.MiembroService;
import com.coworkhub.persistence.entity.MemberStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/miembros")
public class MiembroController {

    private final MiembroService miembroService;

    public MiembroController(MiembroService miembroService) {
        this.miembroService = miembroService;
    }

    @GetMapping
    public List<MiembroResponse> listar(@RequestParam(required = false) String nombre,
                                        @RequestParam(required = false) MemberStatus estado) {
        return miembroService.listar(nombre, estado);
    }

    @GetMapping("/{id}")
    public MiembroResponse obtener(@PathVariable Long id) {
        return miembroService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MiembroResponse registrar(@Valid @RequestBody MiembroCreateRequest request) {
        return miembroService.registrar(request);
    }

    @PutMapping("/{id}")
    public MiembroResponse actualizar(@PathVariable Long id, @Valid @RequestBody MiembroUpdateRequest request) {
        return miembroService.actualizar(id, request);
    }

    @PatchMapping("/{id}/suspender")
    public MiembroResponse suspender(@PathVariable Long id) {
        return miembroService.suspender(id);
    }

    @PatchMapping("/{id}/activar")
    public MiembroResponse activar(@PathVariable Long id) {
        return miembroService.activar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        miembroService.eliminar(id);
    }

    @GetMapping("/{id}/consumo")
    public ConsumoResponse consumo(@PathVariable Long id, @RequestParam(required = false) String mes) {
        return miembroService.consumo(id, RequestParams.month(mes));
    }
}
