package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.ReservaRequest;
import com.coworkhub.business.dto.ReservaResponse;
import com.coworkhub.business.dto.ServicioItemRequest;
import com.coworkhub.business.service.ReservaService;
import com.coworkhub.persistence.entity.BookingStatus;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(@Valid @RequestBody ReservaRequest request) {
        return reservaService.crear(request);
    }

    @GetMapping("/{id}")
    public ReservaResponse obtener(@PathVariable Long id) {
        return reservaService.obtener(id);
    }

    @GetMapping
    public List<ReservaResponse> listar(@RequestParam(required = false) Long miembroId,
                                        @RequestParam(required = false) Long salaId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam(required = false) BookingStatus estado) {
        return reservaService.listar(miembroId, salaId, fecha, estado);
    }

    @PostMapping("/{id}/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse agregarServicio(@PathVariable Long id, @Valid @RequestBody ServicioItemRequest request) {
        return reservaService.agregarServicio(id, request);
    }

    @DeleteMapping("/{id}/servicios/{servicioId}")
    @ResponseStatus(HttpStatus.OK)
    public void quitarServicio(@PathVariable Long id, @PathVariable Long servicioId) {
        reservaService.quitarServicio(id, servicioId);
    }

    @PostMapping("/{id}/confirmar")
    public ReservaResponse confirmar(@PathVariable Long id) {
        return reservaService.confirmar(id);
    }

    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id);
    }

    @PostMapping("/{id}/completar")
    public ReservaResponse completar(@PathVariable Long id) {
        return reservaService.completar(id);
    }
}
