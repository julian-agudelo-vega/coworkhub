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

    private final String clockMode;

    public AppSettingsValidator(@Value("${app.reloj.modo:sistema}") String clockMode) {
        this.clockMode = clockMode;
    }

    @PostConstruct
    void validate() {
        if (!CLOCK_MODES.contains(clockMode.toLowerCase())) {
            throw new IllegalStateException(
                    "app.reloj.modo debe ser 'sistema' o 'demo', pero es '" + clockMode + "'");
        }
        log.info("Configuración validada: app.reloj.modo={}", clockMode);
    }
}
