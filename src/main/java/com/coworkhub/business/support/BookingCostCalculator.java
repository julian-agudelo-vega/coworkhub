package com.coworkhub.business.support;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * RN-07. Costo de la sala de una reserva:
 * las horas que el plan incluye en el mes no se cobran; las excedentes valen
 * hourlyRate × (1 − overageDiscount).
 */
@Component
public class BookingCostCalculator {

    private static final BigDecimal SIXTY = BigDecimal.valueOf(60);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final MonthlyUsageCalculator usageCalculator;

    public BookingCostCalculator(MonthlyUsageCalculator usageCalculator) {
        this.usageCalculator = usageCalculator;
    }

    public BigDecimal roomCost(Member member, Room room, LocalDateTime start, LocalDateTime end) {
        MembershipPlan plan = member.getPlan();
        long bookingMinutes = Duration.between(start, end).toMinutes();
        long includedMinutes = plan.getIncludedHoursPerMonth() * 60L;
        long usedMinutes = usageCalculator.usedMinutes(member.getId(), YearMonth.from(start));
        long remainingMinutes = Math.max(0, includedMinutes - usedMinutes);
        long overageMinutes = Math.max(0, bookingMinutes - remainingMinutes);
        return overageCost(room.getHourlyRate(), plan.getOverageDiscount(), overageMinutes);
    }

    /** hourlyRate × (1 − descuento/100) × horas excedentes, redondeado a 2 decimales. */
    public static BigDecimal overageCost(BigDecimal hourlyRate, BigDecimal discountPercent, long overageMinutes) {
        if (overageMinutes <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal factor = BigDecimal.ONE.subtract(discountPercent.divide(HUNDRED, 4, RoundingMode.HALF_UP));
        return hourlyRate
                .multiply(BigDecimal.valueOf(overageMinutes))
                .multiply(factor)
                .divide(SIXTY, 2, RoundingMode.HALF_UP);
    }
}
