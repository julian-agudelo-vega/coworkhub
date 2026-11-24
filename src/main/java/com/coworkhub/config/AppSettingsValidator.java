package com.coworkhub.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Valida la configuración propia de la aplicación al arrancar.
 * Si algo está mal, la aplicación no arranca y el mensaje dice qué corregir.
 */
@Component
public class AppSettingsValidator {

    private static final Logger log = LoggerFactory.getLogger(AppSettingsValidator.class);
    private static final Set<String> CLOCK_MODES = Set.of("sistema", "demo");

    private static final int MIN_SECRET_BYTES = 32;

    private final String clockMode;
    private final String jwtSecret;
    private final long jwtExpirationMinutes;

    public AppSettingsValidator(@Value("${app.reloj.modo:sistema}") String clockMode,
                                @Value("${app.jwt.secret}") String jwtSecret,
                                @Value("${app.jwt.expiration-minutes}") long jwtExpirationMinutes) {
        this.clockMode = clockMode;
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMinutes = jwtExpirationMinutes;
    }

    @PostConstruct
    void validate() {
        if (!CLOCK_MODES.contains(clockMode.toLowerCase())) {
            throw new IllegalStateException(
                    "app.reloj.modo debe ser 'sistema' o 'demo', pero es '" + clockMode + "'");
        }
        if (jwtSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos " + MIN_SECRET_BYTES + " caracteres (HS256)");
        }
        if (jwtExpirationMinutes <= 0) {
            throw new IllegalStateException("app.jwt.expiration-minutes debe ser mayor que 0");
        }
        log.info("Configuración validada: app.reloj.modo={}, token de {} min", clockMode, jwtExpirationMinutes);
    }
}
