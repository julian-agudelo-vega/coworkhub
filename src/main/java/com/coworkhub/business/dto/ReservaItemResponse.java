package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.BookingItem;

import java.math.BigDecimal;

public record ReservaItemResponse(Long servicioId, String nombre, Integer cantidad, BigDecimal precioUnitarioAplicado,
                                  BigDecimal subtotal) {

    public static ReservaItemResponse from(BookingItem item) {
        return new ReservaItemResponse(item.getService().getId(), item.getService().getName(), item.getQuantity(),
                item.getAppliedUnitPrice(), item.subtotal());
    }
}
