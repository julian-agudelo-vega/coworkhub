package com.coworkhub.business.dto;

import com.coworkhub.persistence.entity.MembershipPlan;

import java.math.BigDecimal;

public record PlanResponse(Long id, String nombre, Integer horasIncluidasMes, BigDecimal descuentoExcedente,
                           Integer maxReservasActivas) {

    public static PlanResponse from(MembershipPlan plan) {
        return new PlanResponse(plan.getId(), plan.getName(), plan.getIncludedHoursPerMonth(),
                plan.getOverageDiscount(), plan.getMaxActiveBookings());
    }
}
