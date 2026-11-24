package com.coworkhub.integration;

import com.coworkhub.business.dto.ReservaRequest;
import com.coworkhub.business.dto.ReservaResponse;
import com.coworkhub.business.dto.ServicioItemRequest;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.service.ReservaService;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reservas contra una base real (H2): cruce de horarios, costo y solicitudes simultáneas. */
@SpringBootTest
class ReservaServiceIntegrationTest {

    @Autowired
    private ReservaService reservaService;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private MembershipPlanRepository planRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private AdditionalServiceRepository serviceRepository;

    private Room room;
    private Member member;
    private AdditionalService coffee;
    private LocalDate day;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Location location = locationRepository.save(new Location("Sede " + suffix, "Bucaramanga", "Calle 1",
                LocalTime.of(7, 0), LocalTime.of(21, 0)));
        room = roomRepository.save(new Room("Sala " + suffix, RoomType.MEETING_ROOM, 10,
                new BigDecimal("50000"), true, location));
        MembershipPlan plan = planRepository.save(new MembershipPlan("Plan " + suffix, 80, new BigDecimal("30"), 8));
        member = memberRepository.save(new Member(suffix, "Miembro " + suffix, suffix + "@correo.com", plan, null));
        coffee = serviceRepository.save(new AdditionalService("Café " + suffix, new BigDecimal("8000")));
        day = LocalDate.now().plusDays(3);
    }

    private ReservaRequest request(LocalTime start, LocalTime end, List<ServicioItemRequest> services) {
        return new ReservaRequest(member.getId(), room.getId(), day.atTime(start), day.atTime(end), 4, services);
    }

    @Test
    void escenario1_reservaConDosServiciosDevuelveElCosto() {
        ReservaResponse response = reservaService.crear(request(LocalTime.of(10, 0), LocalTime.of(12, 0),
                List.of(new ServicioItemRequest(coffee.getId(), 2), new ServicioItemRequest(coffee.getId(), 3))));

        assertThat(response.estado().name()).isEqualTo("PENDING");
        assertThat(response.costoServicios()).isEqualByComparingTo("40000");
        assertThat(response.costoTotal()).isEqualByComparingTo("40000");
    }

    @Test
    void escenarios2y3_cruceDeHorarios() {
        reservaService.crear(request(LocalTime.of(9, 0), LocalTime.of(10, 0), List.of()));

        // Escenario 3: termina justo cuando empieza la otra → no se cruzan.
        ReservaResponse contigua = reservaService.crear(request(LocalTime.of(10, 0), LocalTime.of(11, 0), List.of()));
        assertThat(contigua.id()).isNotNull();

        // Escenario 2: se cruza → 409 RN-01.
        assertThatThrownBy(() -> reservaService.crear(request(LocalTime.of(9, 30), LocalTime.of(10, 30), List.of())))
                .isInstanceOf(BusinessRuleException.class)
                .extracting(e -> ((BusinessRuleException) e).getCode())
                .isEqualTo("RN-01");
    }

    @Test
    void escenario13_dosSolicitudesSimultaneasSoloUnaSeCrea() throws Exception {
        ReservaRequest same = request(LocalTime.of(15, 0), LocalTime.of(16, 0), List.of());
        CountDownLatch start = new CountDownLatch(1);
        Callable<String> attempt = () -> {
            start.await();
            try {
                reservaService.crear(same);
                return "201";
            } catch (BusinessRuleException e) {
                return e.getCode();
            }
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<String> first = pool.submit(attempt);
            Future<String> second = pool.submit(attempt);
            start.countDown();
            List<String> results = List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
            assertThat(results).containsExactlyInAnyOrder("201", "RN-01");
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void cancelarConMasDe24HorasNoTieneCargo() {
        ReservaResponse created = reservaService.crear(request(LocalTime.of(13, 0), LocalTime.of(14, 0), List.of()));
        ReservaResponse cancelled = reservaService.cancelar(created.id());
        assertThat(cancelled.estado().name()).isEqualTo("CANCELLED");
        assertThat(cancelled.cargoCancelacion()).isEqualByComparingTo("0");
    }

    @Test
    void escenario8_confirmarUnaReservaCanceladaEsRN09() {
        ReservaResponse created = reservaService.crear(request(LocalTime.of(17, 0), LocalTime.of(18, 0), List.of()));
        reservaService.cancelar(created.id());
        assertThatThrownBy(() -> reservaService.confirmar(created.id()))
                .isInstanceOf(BusinessRuleException.class)
                .extracting(e -> ((BusinessRuleException) e).getCode())
                .isEqualTo("RN-09");
    }

    @Test
    void reservaQueEmpiezaHoyEnElPasadoEsRN03() {
        LocalDateTime past = LocalDateTime.now().minusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        ReservaRequest request = new ReservaRequest(member.getId(), room.getId(), past, past.plusHours(1), 2, List.of());
        assertThatThrownBy(() -> reservaService.crear(request))
                .isInstanceOf(BusinessRuleException.class)
                .extracting(e -> ((BusinessRuleException) e).getCode())
                .isEqualTo("RN-03");
    }
}
