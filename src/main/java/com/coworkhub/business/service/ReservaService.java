package com.coworkhub.business.service;

import com.coworkhub.business.dto.ReservaRequest;
import com.coworkhub.business.dto.ReservaResponse;
import com.coworkhub.business.dto.ServicioItemRequest;
import com.coworkhub.persistence.entity.BookingStatus;

import java.time.LocalDate;
import java.util.List;

public interface ReservaService {

    /** RF-04. request.miembroId() ya debe venir resuelto. */
    ReservaResponse crear(ReservaRequest request);

    ReservaResponse obtener(Long id);

    /** RF-05: por miembro, por sala y fecha, o por estado. Sin filtros devuelve todas. */
    List<ReservaResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado);

    ReservaResponse agregarServicio(Long id, ServicioItemRequest request);

    void quitarServicio(Long id, Long servicioId);

    ReservaResponse confirmar(Long id);

    ReservaResponse cancelar(Long id);

    ReservaResponse completar(Long id);
}
