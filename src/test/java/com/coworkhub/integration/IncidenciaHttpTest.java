package com.coworkhub.integration;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Escenarios de aceptación del examen: incidencias sobre reservas. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IncidenciaHttpTest {

    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
    private static final String BODY = "{\"tipo\":\"EQUIPMENT\",\"descripcion\":\"El proyector no enciende\"}";

    @Autowired
    private Environment environment;
    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MembershipPlanRepository planRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient http = HttpClient.newHttpClient();
    private Long roomId;
    private Long completedBookingId;
    private Long cancelledBookingId;
    private Long otherMemberBookingId;

    @BeforeAll
    void setUp() {
        userAccountRepository.save(new UserAccount("admin_inc", passwordEncoder.encode("Admin123*"), Role.ADMIN));
        MembershipPlan plan = planRepository.save(new MembershipPlan("Plan Incidencias", 10, new BigDecimal("10"), 4));
        Member ana = memberRepository.save(new Member("9001", "Ana Inc", "ana.inc@correo.com", plan,
                new UserAccount("ana_inc", passwordEncoder.encode("Ana123*"), Role.MEMBER)));
        Member carlos = memberRepository.save(new Member("9002", "Carlos Inc", "carlos.inc@correo.com", plan,
                new UserAccount("carlos_inc", passwordEncoder.encode("Carlos123*"), Role.MEMBER)));
        Location location = locationRepository.save(new Location("Sede Incidencias", "Bucaramanga", "Calle 3",
                LocalTime.of(7, 0), LocalTime.of(21, 0)));
        Room room = roomRepository.save(new Room("Sala Incidencias", RoomType.MEETING_ROOM, 8,
                new BigDecimal("40000"), true, location));
        roomId = room.getId();
        LocalDate day = LocalDate.now().minusDays(2);

        Booking completed = new Booking(room, ana, day.atTime(9, 0), day.atTime(10, 0), 2);
        completed.changeStatus(BookingStatus.CONFIRMED);
        completed.changeStatus(BookingStatus.COMPLETED);
        completedBookingId = bookingRepository.save(completed).getId();

        Booking cancelled = new Booking(room, ana, day.atTime(11, 0), day.atTime(12, 0), 2);
        cancelled.cancel(BigDecimal.ZERO);
        cancelledBookingId = bookingRepository.save(cancelled).getId();

        Booking other = new Booking(room, carlos, day.atTime(13, 0), day.atTime(14, 0), 2);
        other.changeStatus(BookingStatus.CONFIRMED);
        otherMemberBookingId = bookingRepository.save(other).getId();
    }

    private String url(String path) {
        return "http://localhost:" + environment.getProperty("local.server.port") + path;
    }

    private String login(String user, String password) throws Exception {
        HttpResponse<String> response = http.send(HttpRequest.newBuilder(URI.create(url("/auth/login")))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"usuario\":\"" + user + "\",\"contrasena\":\"" + password + "\"}")).build(),
                HttpResponse.BodyHandlers.ofString());
        Matcher matcher = TOKEN.matcher(response.body());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private HttpResponse<String> report(Long bookingId, String token, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url("/api/reservas/" + bookingId + "/incidencia")))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(url(path)))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @Order(1)
    void escenario1_miembroReportaEnSuReservaCompletada() throws Exception {
        HttpResponse<String> response = report(completedBookingId, login("ana_inc", "Ana123*"), BODY);
        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).contains("\"reservaId\":" + completedBookingId).contains("\"tipo\":\"EQUIPMENT\"")
                .contains("\"fecha\"");
    }

    @Test
    @Order(2)
    void escenario2_segundaIncidenciaEnLaMismaReservaEsEX02() throws Exception {
        HttpResponse<String> response = report(completedBookingId, login("ana_inc", "Ana123*"), BODY);
        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(response.body()).contains("\"codigo\":\"EX-02\"");
    }

    @Test
    @Order(3)
    void escenario3_reservaCanceladaEsEX01() throws Exception {
        HttpResponse<String> response = report(cancelledBookingId, login("ana_inc", "Ana123*"), BODY);
        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(response.body()).contains("\"codigo\":\"EX-01\"");
    }

    @Test
    @Order(4)
    void escenario4_sinTipoODescripcionEnBlancoEs400() throws Exception {
        String token = login("ana_inc", "Ana123*");
        assertThat(report(cancelledBookingId, token, "{\"descripcion\":\"Sin tipo\"}").statusCode()).isEqualTo(400);
        assertThat(report(cancelledBookingId, token, "{\"tipo\":\"NOISE\",\"descripcion\":\"   \"}").statusCode())
                .isEqualTo(400);
    }

    @Test
    @Order(5)
    void escenario5_reservaDeOtroMiembroEs403() throws Exception {
        HttpResponse<String> response = report(otherMemberBookingId, login("ana_inc", "Ana123*"), BODY);
        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    @Order(6)
    void escenario6_sinTokenEs401() throws Exception {
        assertThat(report(completedBookingId, null, BODY).statusCode()).isEqualTo(401);
    }

    @Test
    @Order(7)
    void escenario7_resumenDeLaSalaConTotalesCorrectos() throws Exception {
        String token = login("admin_inc", "Admin123*");
        HttpResponse<String> response = get("/api/salas/" + roomId + "/incidencias/resumen", token);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"total\":1").contains("\"porTipo\":{\"EQUIPMENT\":1}");

        HttpResponse<String> list = get("/api/salas/" + roomId + "/incidencias", token);
        assertThat(list.statusCode()).isEqualTo(200);
        assertThat(list.body()).contains("El proyector no enciende");
    }

    @Test
    @Order(8)
    void escenario8_salaInexistenteEs404() throws Exception {
        HttpResponse<String> response = get("/api/salas/999999/incidencias", login("admin_inc", "Admin123*"));
        assertThat(response.statusCode()).isEqualTo(404);
    }
}
