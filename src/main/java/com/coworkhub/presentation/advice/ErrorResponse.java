package com.coworkhub.presentation.advice;

/**
 * Cuerpo único de error. codigo es la regla violada (RN-xx) o el tipo de error.
 * Ejemplo: {"error": "La sala ya está reservada en ese horario", "codigo": "RN-01", "timestamp": "2030-06-03T13:00:00Z"}
 */
public record ErrorResponse(String error, String codigo, String timestamp) {
}
