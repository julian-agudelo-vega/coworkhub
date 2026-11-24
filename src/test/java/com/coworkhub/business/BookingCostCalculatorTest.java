package com.coworkhub.business;

import com.coworkhub.business.support.BookingCostCalculator;
import com.coworkhub.business.support.MonthlyUsageCalculator;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** RN-07: horas incluidas sin costo; las excedentes a hourlyRate × (1 − descuento). */
class BookingCostCalculatorTest {

    private final MonthlyUsageCalculator usage = mock(MonthlyUsageCalculator.class);
    private final BookingCostCalculator calculator = new BookingCostCalculator(usage);

    private final Location location = new Location("Centro", "Bucaramanga", "Calle 1",
            LocalTime.of(7, 0), LocalTime.of(21, 0));
    private final Room room = new Room("Sala Andes", RoomType.MEETING_ROOM, 10, new BigDecimal("50000"), true, location);
    private final MembershipPlan plan = new MembershipPlan("Profesional", 10, new BigDecimal("20"), 4);
    private final Member member = new Member("1", "Ana", "ana@correo.com", plan, null);
    private final LocalDateTime start = LocalDateTime.of(2030, 6, 5, 10, 0);

    @Test
    void dentroDeLasHorasIncluidasNoSeCobra() {
        when(usage.usedMinutes(isNull(), any())).thenReturn(2 * 60L);
        assertThat(calculator.roomCost(member, room, start, start.plusHours(3))).isEqualByComparingTo("0");
    }

    @Test
    void soloSeCobranLasHorasExcedentesConDescuento() {
        // Usadas 9 h de 10: de una reserva de 3 h, 1 h es gratis y 2 h se cobran a 50.000 × 0,8.
        when(usage.usedMinutes(isNull(), any())).thenReturn(9 * 60L);
        assertThat(calculator.roomCost(member, room, start, start.plusHours(3))).isEqualByComparingTo("80000");
    }

    @Test
    void mediaHoraExcedenteSeCobraProporcional() {
        when(usage.usedMinutes(isNull(), any())).thenReturn(10 * 60L);
        assertThat(calculator.roomCost(member, room, start, start.plusMinutes(30))).isEqualByComparingTo("20000");
    }
}
