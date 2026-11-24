package com.coworkhub.presentation.controller;

import com.coworkhub.business.exception.InvalidRequestException;

import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Conversión de parámetros de texto con mensajes de error claros (400). */
final class RequestParams {

    private RequestParams() {
    }

    static LocalTime time(String name, String value) {
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("El parámetro " + name + " debe tener el formato HH:mm");
        }
    }

    static YearMonth month(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("El parámetro mes debe tener el formato yyyy-MM");
        }
    }
}
