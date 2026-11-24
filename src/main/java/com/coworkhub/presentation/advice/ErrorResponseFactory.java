package com.coworkhub.presentation.advice;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Arma el cuerpo de error con la hora real (UTC). */
@Component
public class ErrorResponseFactory {

    private final Clock clock;

    public ErrorResponseFactory(@Qualifier("systemClock") Clock clock) {
        this.clock = clock;
    }

    public ErrorResponse create(String message, String code) {
        return new ErrorResponse(message, code, Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString());
    }

    /** JSON del error escrito a mano, para los filtros de seguridad que responden fuera de Spring MVC. */
    public String toJson(String message, String code) {
        ErrorResponse error = create(message, code);
        return "{\"error\":\"" + escape(error.error()) + "\",\"codigo\":\"" + escape(error.codigo())
                + "\",\"timestamp\":\"" + error.timestamp() + "\"}";
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
