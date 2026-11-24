package com.coworkhub.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Date;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * La hora actual se inyecta como {@link Clock} en lugar de llamar a LocalDateTime.now().
 * Así las reglas RN-03 y RN-08 se pueden probar con una hora fija.
 *
 * <ul>
 *   <li>{@code systemClock}: el reloj real del sistema.</li>
 *   <li>{@code demoClock}: reloj fijo en la fecha de la base de datos (CURDATE()) a la hora
 *       {@code app.reloj.hora-demo}. Es la misma fecha que usa import.sql, así los escenarios
 *       de Postman siempre dan el mismo resultado.</li>
 *   <li>{@code businessClock} (@Primary): el que usan los servicios; elige uno según {@code app.reloj.modo}.</li>
 * </ul>
 */
@Configuration
public class ClockConfig {

    private static final Logger log = LoggerFactory.getLogger(ClockConfig.class);

    @Bean("systemClock")
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }

    @Bean("demoClock")
    @Lazy
    public Clock demoClock(JdbcTemplate jdbcTemplate,
                           @Value("${app.reloj.hora-demo:08:00}") String demoTimeText) {
        LocalTime demoTime = LocalTime.parse(demoTimeText);
        Date today = jdbcTemplate.queryForObject("SELECT CURDATE()", Date.class);
        LocalDate date = today != null ? today.toLocalDate() : LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();
        log.info("Reloj de demostración fijo en {} {}", date, demoTime);
        return Clock.fixed(date.atTime(demoTime).atZone(zone).toInstant(), zone);
    }

    @Bean
    @Primary
    public Clock businessClock(@Value("${app.reloj.modo:sistema}") String mode,
                               @Qualifier("systemClock") Clock systemClock,
                               @Qualifier("demoClock") ObjectProvider<Clock> demoClock) {
        return "demo".equalsIgnoreCase(mode) ? demoClock.getObject() : systemClock;
    }
}
