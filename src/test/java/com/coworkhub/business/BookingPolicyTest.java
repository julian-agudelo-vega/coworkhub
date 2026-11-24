package com.coworkhub.business;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.support.BookingPolicy;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Reglas de reserva con la hora fijada por un Clock: "ahora" es el 3 de junio de 2030 a las 08:00.
 */
class BookingPolicyTest {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Clock CLOCK = Clock.fixed(
            LocalDateTime.of(2030, 6, 3, 8, 0).atZone(ZONE).toInstant(), ZONE);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

    private final BookingPolicy policy = new BookingPolicy();
    private final Location location = new Location("Centro", "Bucaramanga", "Calle 1",
            LocalTime.of(7, 0), LocalTime.of(21, 0));
    private final Room room = new Room("Sala Andes", RoomType.MEETING_ROOM, 10, new BigDecimal("50000"), true, location);
    private final MembershipPlan plan = new MembershipPlan("Básico", 10, new BigDecimal("10"), 2);
    private final Member member = new Member("1", "Ana", "ana@correo.com", plan, null);

    private static void assertRule(Runnable action, String code) {
        assertThatThrownBy(action::run)
                .isInstanceOf(BusinessRuleException.class)
                .extracting(e -> ((BusinessRuleException) e).getCode())
                .isEqualTo(code);
    }

    private Booking bookingAt(LocalDateTime start, String roomCost) {
        Booking booking = new Booking(room, member, start, start.plusHours(2), 4);
        booking.assignRoomCost(new BigDecimal(roomCost));
        return booking;
    }

    @Nested
    @DisplayName("RN-02 duración")
    class Duration {

        @Test
        void reservaDe45MinutosEsRechazada() {
            LocalDateTime start = NOW.plusDays(1).withHour(10);
            assertRule(() -> policy.validateDuration(start, start.plusMinutes(45)), "RN-02");
        }

        @Test
        void reservaDeMasDe8HorasEsRechazada() {
            LocalDateTime start = NOW.plusDays(1).withHour(8);
            assertRule(() -> policy.validateDuration(start, start.plusHours(8).plusMinutes(30)), "RN-02");
        }

        @Test
        void reservaQueTerminaOtroDiaEsRechazada() {
            LocalDateTime start = NOW.plusDays(1).withHour(22);
            assertRule(() -> policy.validateDuration(start, start.plusHours(3)), "RN-02");
        }

        @Test
        void reservaDe90MinutosEsValida() {
            LocalDateTime start = NOW.plusDays(1).withHour(10);
            policy.validateDuration(start, start.plusMinutes(90));
        }
    }

    @Nested
    @DisplayName("RN-03 horario y anticipación")
    class Schedule {

        @Test
        void fueraDelHorarioDeLaSedeEsRechazada() {
            LocalDateTime start = NOW.plusDays(1).withHour(5);
            assertRule(() -> policy.validateSchedule(location, start, start.plusHours(1), NOW), "RN-03");
        }

        @Test
        void conMenosDeUnaHoraDeAnticipacionEsRechazada() {
            LocalDateTime start = NOW.plusMinutes(30);
            assertRule(() -> policy.validateSchedule(location, start, start.plusHours(1), NOW), "RN-03");
        }

        @Test
        void conUnaHoraExactaDeAnticipacionEsValida() {
            LocalDateTime start = NOW.plusHours(1);
            policy.validateSchedule(location, start, start.plusHours(1), NOW);
        }
    }

    @Nested
    @DisplayName("RN-08 cancelación")
    class Cancellation {

        @Test
        void con30HorasNoHayCargo() {
            assertThat(policy.cancellationFee(bookingAt(NOW.plusHours(30), "80000"), NOW))
                    .isEqualByComparingTo("0");
        }

        @Test
        void conExactamente24HorasNoHayCargo() {
            assertThat(policy.cancellationFee(bookingAt(NOW.plusHours(24), "80000"), NOW))
                    .isEqualByComparingTo("0");
        }

        @Test
        void con5HorasSeCobraElCincuentaPorCiento() {
            assertThat(policy.cancellationFee(bookingAt(NOW.plusHours(5), "80000"), NOW))
                    .isEqualByComparingTo("40000");
        }

        @Test
        void conExactamente2HorasSeCobraElCincuentaPorCiento() {
            assertThat(policy.cancellationFee(bookingAt(NOW.plusHours(2), "72000"), NOW))
                    .isEqualByComparingTo("36000");
        }

        @Test
        void con1HoraNoSePuedeCancelar() {
            assertRule(() -> policy.cancellationFee(bookingAt(NOW.plusHours(1), "80000"), NOW), "RN-08");
        }

        @Test
        void siYaEmpezoNoSePuedeCancelar() {
            assertRule(() -> policy.cancellationFee(bookingAt(NOW.minusMinutes(10), "80000"), NOW), "RN-08");
        }
    }

    @Nested
    @DisplayName("RN-04, RN-05, RN-06, RN-09 y RN-10")
    class OtherRules {

        @Test
        void salaInactivaEsRechazada() {
            room.setActive(false);
            assertRule(() -> policy.validateRoom(room, 2), "RN-04");
        }

        @Test
        void asistentesSobreLaCapacidadSonRechazados() {
            assertRule(() -> policy.validateRoom(room, 11), "RN-04");
        }

        @Test
        void miembroSuspendidoNoReserva() {
            member.setStatus(com.coworkhub.persistence.entity.MemberStatus.SUSPENDED);
            assertRule(() -> policy.validateMember(member), "RN-05");
        }

        @Test
        void noSuperaElMaximoDeReservasActivas() {
            assertRule(() -> policy.validateActiveBookings(member, 2), "RN-06");
        }

        @Test
        void confirmarUnaReservaCanceladaEsRechazado() {
            Booking booking = bookingAt(NOW.plusDays(2), "0");
            booking.cancel(BigDecimal.ZERO);
            assertRule(() -> policy.validateTransition(booking, BookingStatus.CONFIRMED), "RN-09");
        }

        @Test
        void serviciosNoSeCambianSiLaReservaEstaConfirmada() {
            Booking booking = bookingAt(NOW.plusDays(2), "0");
            booking.changeStatus(BookingStatus.CONFIRMED);
            assertRule(() -> policy.validateServicesEditable(booking), "RN-10");
        }
    }
}
