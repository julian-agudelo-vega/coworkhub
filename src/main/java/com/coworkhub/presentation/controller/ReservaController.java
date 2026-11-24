package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ReservaRequest;
import com.coworkhub.business.dto.ReservaResponse;
import com.coworkhub.business.dto.ServicioItemRequest;
import com.coworkhub.business.service.ReservaService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.security.OwnershipEvaluator;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "Reservas", description = "Reservas de salas (RF-04 a RF-09).")
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final OwnershipEvaluator ownership;

    public ReservaController(ReservaService reservaService, OwnershipEvaluator ownership) {
        this.reservaService = reservaService;
        this.ownership = ownership;
    }

    @PreAuthorize("@ownership.canBookFor(#request.miembroId())")
    @Operation(summary = "Crea una reserva", description = "Aplica RN-01 a RN-07 y devuelve el costo calculado. Un MEMBER solo reserva a su nombre (puede omitir miembroId).")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(@Valid @RequestBody ReservaRequest request) {
        // Un MEMBER puede omitir miembroId: se usa el suyo.
        Long miembroId = request.miembroId() != null
                ? request.miembroId()
                : ownership.currentMemberId().orElse(null);
        return reservaService.crear(request.withMiembroId(miembroId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.ownsBooking(#id)")
    @Operation(summary = "Consulta una reserva", description = "ADMIN, RECEPTIONIST, o el MEMBER dueño de la reserva.")
    @GetMapping("/{id}")
    public ReservaResponse obtener(@PathVariable Long id) {
        return reservaService.obtener(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.isSelf(#miembroId)")
    @Operation(summary = "Lista reservas con un filtro", description = "Use un filtro: miembroId, salaId + fecha, o estado. Un MEMBER solo puede usar su propio miembroId.")
    @GetMapping
    public List<ReservaResponse> listar(@RequestParam(required = false) Long miembroId,
                                        @RequestParam(required = false) Long salaId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam(required = false) BookingStatus estado) {
        return reservaService.listar(miembroId, salaId, fecha, estado);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.ownsBooking(#id)")
    @Operation(summary = "Agrega un servicio", description = "Solo si la reserva está PENDING (RN-10). Guarda el precio vigente y recalcula el costo.")
    @PostMapping("/{id}/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse agregarServicio(@PathVariable Long id, @Valid @RequestBody ServicioItemRequest request) {
        return reservaService.agregarServicio(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.ownsBooking(#id)")
    @Operation(summary = "Quita un servicio", description = "Solo si la reserva está PENDING (RN-10). Recalcula el costo. Responde 200 sin cuerpo.")
    @DeleteMapping("/{id}/servicios/{servicioId}")
    @ResponseStatus(HttpStatus.OK)
    public void quitarServicio(@PathVariable Long id, @PathVariable Long servicioId) {
        reservaService.quitarServicio(id, servicioId);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Confirma una reserva", description = "PENDING → CONFIRMED (RN-09). Acceso: ADMIN, RECEPTIONIST.")
    @PostMapping("/{id}/confirmar")
    public ReservaResponse confirmar(@PathVariable Long id) {
        return reservaService.confirmar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @ownership.ownsBooking(#id)")
    @Operation(summary = "Cancela una reserva", description = "RN-08: con 24 h o más, sin cargo; entre 24 h y 2 h, 50 % del costo de la sala; con menos de 2 h, 409. Devuelve el cargo en cargoCancelacion.")
    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Completa una reserva", description = "CONFIRMED → COMPLETED (RN-09). Acceso: ADMIN, RECEPTIONIST.")
    @PostMapping("/{id}/completar")
    public ReservaResponse completar(@PathVariable Long id) {
        return reservaService.completar(id);
    }
}
