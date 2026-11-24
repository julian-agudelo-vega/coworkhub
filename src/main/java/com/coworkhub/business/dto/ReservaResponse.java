package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservaResponse(Long id, Long miembroId, String miembroNombre, Long salaId, String salaNombre,
                              String sedeNombre, LocalDateTime inicio, LocalDateTime fin, Integer asistentes,
                              BookingStatus estado, BigDecimal costoSala, BigDecimal costoServicios,
                              BigDecimal costoTotal, BigDecimal cargoCancelacion,
                              List<ReservaItemResponse> servicios) {

    public static ReservaResponse from(Booking booking) {
        return new ReservaResponse(booking.getId(), booking.getMember().getId(), booking.getMember().getFullName(),
                booking.getRoom().getId(), booking.getRoom().getName(), booking.getRoom().getLocation().getName(),
                booking.getStartTime(), booking.getEndTime(), booking.getAttendees(), booking.getStatus(),
                booking.getRoomCost(), booking.getServicesCost(), booking.getTotalCost(),
                booking.getCancellationFee(),
                booking.getItems().stream().map(ReservaItemResponse::from).toList());
    }
}
