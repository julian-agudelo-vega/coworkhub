package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ConsumoResponse;
import com.coworkhub.business.dto.MiembroCreateRequest;
import com.coworkhub.business.dto.MiembroResponse;
import com.coworkhub.business.dto.MiembroUpdateRequest;
import com.coworkhub.business.service.MiembroService;
import com.coworkhub.persistence.entity.MemberStatus;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
@Tag(name = "Miembros", description = "Miembros del coworking y su consumo (RF-02, RF-10).")
@RequestMapping("/api/miembros")
public class MiembroController {

    private final MiembroService miembroService;

    public MiembroController(MiembroService miembroService) {
        this.miembroService = miembroService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Lista los miembros", description = "Filtros opcionales: nombre (contiene) y estado (ACTIVE o SUSPENDED). Acceso: ADMIN, RECEPTIONIST.")
    @GetMapping
    public List<MiembroResponse> listar(@RequestParam(required = false) String nombre,
                                        @RequestParam(required = false) MemberStatus estado) {
        return miembroService.listar(nombre, estado);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.isSelf(#id)")
    @Operation(summary = "Consulta un miembro", description = "ADMIN, RECEPTIONIST, o el MEMBER dueño de los datos.")
    @GetMapping("/{id}")
    public MiembroResponse obtener(@PathVariable Long id) {
        return miembroService.obtener(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Registra un miembro y su usuario", description = "Crea el miembro y su cuenta con rol MEMBER en la misma operación. RN-11: documento, email y usuario únicos. Acceso: ADMIN, RECEPTIONIST.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MiembroResponse registrar(@Valid @RequestBody MiembroCreateRequest request) {
        return miembroService.registrar(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Actualiza nombre, email y plan", description = "Acceso: ADMIN, RECEPTIONIST.")
    @PutMapping("/{id}")
    public MiembroResponse actualizar(@PathVariable Long id, @Valid @RequestBody MiembroUpdateRequest request) {
        return miembroService.actualizar(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Suspende un miembro", description = "Un miembro suspendido no puede reservar (RN-05). Acceso: ADMIN, RECEPTIONIST.")
    @PatchMapping("/{id}/suspender")
    public MiembroResponse suspender(@PathVariable Long id) {
        return miembroService.suspender(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Reactiva un miembro", description = "Acceso: ADMIN, RECEPTIONIST.")
    @PatchMapping("/{id}/activar")
    public MiembroResponse activar(@PathVariable Long id) {
        return miembroService.activar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Elimina un miembro", description = "RN-12: no se elimina si tiene reservas. Acceso: ADMIN, RECEPTIONIST.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void eliminar(@PathVariable Long id) {
        miembroService.eliminar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.isSelf(#id)")
    @Operation(summary = "Consumo mensual de horas", description = "Horas incluidas, usadas, restantes y excedentes del mes (yyyy-MM; por defecto el actual). ADMIN, RECEPTIONIST, o el MEMBER dueño.")
    @GetMapping("/{id}/consumo")
    public ConsumoResponse consumo(@PathVariable Long id, @RequestParam(required = false) String mes) {
        return miembroService.consumo(id, RequestParams.month(mes));
    }
}
