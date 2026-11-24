package com.coworkhub.business.dto;

import java.math.BigDecimal;

/** RF-10: consumo mensual de horas de un miembro. */
public record ConsumoResponse(Long miembroId, String mes, BigDecimal horasIncluidas, BigDecimal horasUsadas,
                              BigDecimal horasRestantes, BigDecimal horasExcedentes) {
}
