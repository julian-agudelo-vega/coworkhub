package com.coworkhub.business.support;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.Room;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Reglas de negocio de las reservas que no necesitan base de datos.
 * Reciben "ahora" como parámetro: así se prueban con cualquier hora.
 */
@Component
public class BookingPolicy {

    static final long MIN_MINUTES = 30;
    static final long MAX_MINUTES = 8 * 60;
    static final long SLOT_MINUTES = 30;
    static final Duration MIN_ADVANCE = Duration.ofHours(1);
    static final Duration FREE_CANCELLATION = Duration.ofHours(24);
    static final Duration MIN_CANCELLATION = Duration.ofHours(2);
    static final BigDecimal LATE_CANCELLATION_RATE = new BigDecimal("0.50");

    /** RN-02: entre 30 min y 8 h, en múltiplos de 30 min, el mismo día. */
    public void validateDuration(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BusinessRuleException(BusinessRules.RN_02, "La hora de fin debe ser posterior a la de inicio");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new BusinessRuleException(BusinessRules.RN_02, "La reserva debe empezar y terminar el mismo día");
        }
        if (start.getMinute() % SLOT_MINUTES != 0 || start.getSecond() != 0 || start.getNano() != 0) {
            throw new BusinessRuleException(BusinessRules.RN_02, "La reserva debe empezar en punto o a la media hora");
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES || minutes % SLOT_MINUTES != 0
                || Duration.between(start, end).toSecondsPart() != 0) {
            throw new BusinessRuleException(BusinessRules.RN_02,
                    "La reserva debe durar entre 30 min y 8 h, en múltiplos de 30 min");
        }
    }

    /** RN-03: dentro del horario de la sede, futura y con al menos 1 h de anticipación. */
    public void validateSchedule(Location location, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start.toLocalTime().isBefore(location.getOpeningTime())
                || end.toLocalTime().isAfter(location.getClosingTime())) {
            throw new BusinessRuleException(BusinessRules.RN_03,
                    "La reserva debe estar dentro del horario de la sede (" + location.getOpeningTime()
                            + " a " + location.getClosingTime() + ")");
        }
        if (start.isBefore(now.plus(MIN_ADVANCE))) {
            throw new BusinessRuleException(BusinessRules.RN_03,
                    "La reserva debe ser futura y hacerse con al menos 1 h de anticipación");
        }
    }

    /** RN-04: sala activa y asistentes dentro de la capacidad. */
    public void validateRoom(Room room, int attendees) {
        if (!room.isActive()) {
            throw new BusinessRuleException(BusinessRules.RN_04, "La sala no está activa");
        }
        if (attendees > room.getCapacity()) {
            throw new BusinessRuleException(BusinessRules.RN_04,
                    "Los asistentes (" + attendees + ") superan la capacidad de la sala (" + room.getCapacity() + ")");
        }
    }

    /** RN-05: solo reserva un miembro ACTIVE. */
    public void validateMember(Member member) {
        if (!member.isActive()) {
            throw new BusinessRuleException(BusinessRules.RN_05, "El miembro está suspendido y no puede reservar");
        }
    }

    /** RN-06: no superar las reservas activas futuras que permite el plan. */
    public void validateActiveBookings(Member member, long activeFutureBookings) {
        int max = member.getPlan().getMaxActiveBookings();
        if (activeFutureBookings >= max) {
            throw new BusinessRuleException(BusinessRules.RN_06,
                    "El miembro ya tiene " + activeFutureBookings + " reservas activas futuras; su plan permite " + max);
        }
    }

    /** RN-09: solo las transiciones permitidas. */
    public void validateTransition(Booking booking, BookingStatus target) {
        if (!booking.getStatus().canTransitionTo(target)) {
            throw new BusinessRuleException(BusinessRules.RN_09,
                    "No se puede pasar una reserva de " + booking.getStatus() + " a " + target);
        }
    }

    /** RN-10: los servicios solo se cambian mientras la reserva está PENDING. */
    public void validateServicesEditable(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException(BusinessRules.RN_10,
                    "Los servicios solo se pueden cambiar mientras la reserva está PENDING");
        }
    }

    /**
     * RN-08: con 24 h o más de anticipación, sin cargo; entre 24 h y 2 h, 50 % del costo de la sala;
     * con menos de 2 h, o si ya empezó, no se puede cancelar.
     */
    public BigDecimal cancellationFee(Booking booking, LocalDateTime now) {
        Duration advance = Duration.between(now, booking.getStartTime());
        if (advance.compareTo(MIN_CANCELLATION) < 0) {
            throw new BusinessRuleException(BusinessRules.RN_08,
                    "No se puede cancelar con menos de 2 h de anticipación o si la reserva ya empezó");
        }
        if (advance.compareTo(FREE_CANCELLATION) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return booking.getRoomCost().multiply(LATE_CANCELLATION_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
