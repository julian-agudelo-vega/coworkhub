package com.coworkhub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Publica en /actuator/info la fecha y hora que usa la aplicación.
 * La colección de Postman la lee para armar las fechas de los escenarios.
 */
@Component
public class ClockInfoContributor implements InfoContributor {

    private final Clock clock;
    private final String mode;

    public ClockInfoContributor(Clock clock, @Value("${app.reloj.modo:sistema}") String mode) {
        this.clock = clock;
        this.mode = mode;
    }

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("reloj", Map.of(
                "modo", mode,
                "hoy", LocalDate.now(clock).toString(),
                "ahora", LocalDateTime.now(clock).toString()));
    }
}
