package com.coworkhub.business.support;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.repository.BookingRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Calcula las horas que un miembro consume en un mes (RN-07, RF-10).
 *
 * <p>Consumen horas las reservas PENDING, CONFIRMED y COMPLETED. Una reserva CANCELLED solo
 * consume horas si se canceló tarde y pagó cargo (RN-08: las horas se devuelven únicamente
 * cuando se cancela con 24 h o más de anticipación).</p>
 */
@Component
public class MonthlyUsageCalculator {

    private static final BigDecimal SIXTY = BigDecimal.valueOf(60);

    private final BookingRepository bookingRepository;

    public MonthlyUsageCalculator(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public long usedMinutes(Long memberId, YearMonth month) {
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay();
        return bookingRepository
                .findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThan(memberId, from, to)
                .stream()
                .filter(MonthlyUsageCalculator::consumesHours)
                .mapToLong(Booking::durationMinutes)
                .sum();
    }

    static boolean consumesHours(Booking booking) {
        return booking.getStatus() != BookingStatus.CANCELLED
                || booking.getCancellationFee().signum() > 0;
    }

    public static BigDecimal toHours(long minutes) {
        return BigDecimal.valueOf(minutes).divide(SIXTY, 2, RoundingMode.HALF_UP);
    }
}
