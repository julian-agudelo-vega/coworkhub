package com.coworkhub.integration;

import com.coworkhub.persistence.entity.Booking;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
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

/**
 * Seguridad y códigos HTTP sobre el servidor real (escenarios 9, 10, 12 y 14).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SecurityHttpTest {

    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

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
    private Long carlosBookingId;
    private Long anaBookingId;

    @BeforeAll
    void setUp() {
        userAccountRepository.save(new UserAccount("admin_t", passwordEncoder.encode("Admin123*"), Role.ADMIN));
        MembershipPlan plan = planRepository.save(new MembershipPlan("Plan HTTP", 10, new BigDecimal("10"), 4));
        Member ana = memberRepository.save(new Member("111", "Ana Test", "ana.t@correo.com", plan,
                new UserAccount("ana_t", passwordEncoder.encode("Ana123*"), Role.MEMBER)));
        Member carlos = memberRepository.save(new Member("222", "Carlos Test", "carlos.t@correo.com", plan,
                new UserAccount("carlos_t", passwordEncoder.encode("Carlos123*"), Role.MEMBER)));
        Member suspended = new Member("333", "Jorge Test", "jorge.t@correo.com", plan, null);
        suspended.setStatus(com.coworkhub.persistence.entity.MemberStatus.SUSPENDED);
        memberRepository.save(suspended);

        Location location = locationRepository.save(new Location("Sede HTTP", "Bucaramanga", "Calle 2",
                LocalTime.of(7, 0), LocalTime.of(21, 0)));
        Room room = roomRepository.save(new Room("Sala HTTP", RoomType.MEETING_ROOM, 8,
                new BigDecimal("40000"), true, location));
        LocalDate day = LocalDate.now().plusDays(4);
        carlosBookingId = bookingRepository.save(new Booking(room, carlos, day.atTime(9, 0), day.atTime(10, 0), 2)).getId();
        anaBookingId = bookingRepository.save(new Booking(room, ana, day.atTime(11, 0), day.atTime(12, 0), 2)).getId();
    }

    private String url(String path) {
        return "http://localhost:" + environment.getProperty("local.server.port") + path;
    }

    private HttpResponse<String> send(HttpRequest.Builder builder) throws IOException, InterruptedException {
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String login(String user, String password) throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(url("/auth/login")))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"usuario\":\"" + user + "\",\"contrasena\":\"" + password + "\"}")));
        assertThat(response.statusCode()).isEqualTo(200);
        Matcher matcher = TOKEN.matcher(response.body());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url(path))).GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return send(builder);
    }

    @Test
    void healthEsPublico() throws Exception {
        HttpResponse<String> response = get("/actuator/health", null);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("UP");
    }

    @Test
    void loginConContrasenaIncorrectaEs401() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(url("/auth/login")))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"usuario\":\"ana_t\",\"contrasena\":\"mala\"}")));
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.body()).contains("\"codigo\":\"UNAUTHORIZED\"");
    }

    @Test
    void escenario10_sinTokenEs401() throws Exception {
        HttpResponse<String> response = get("/api/sedes", null);
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.body()).contains("\"codigo\":\"UNAUTHORIZED\"");
    }

    @Test
    void escenario10_tokenAlteradoEs401() throws Exception {
        String token = login("ana_t", "Ana123*");
        String tampered = token.substring(0, token.length() - 3) + (token.endsWith("AAA") ? "BBB" : "AAA");
        HttpResponse<String> response = get("/api/sedes", tampered);
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.body()).contains("\"codigo\":\"UNAUTHORIZED\"");
    }

    @Test
    void escenario9_miembroConsultaReservaDeOtroEs403() throws Exception {
        String token = login("ana_t", "Ana123*");
        HttpResponse<String> response = get("/api/reservas/" + carlosBookingId, token);
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).contains("\"codigo\":\"RN-13\"");
    }

    @Test
    void miembroConsultaSuPropiaReserva() throws Exception {
        String token = login("ana_t", "Ana123*");
        assertThat(get("/api/reservas/" + anaBookingId, token).statusCode()).isEqualTo(200);
    }

    @Test
    void miembroNoPuedeListarMiembros() throws Exception {
        String token = login("ana_t", "Ana123*");
        assertThat(get("/api/miembros", token).statusCode()).isEqualTo(403);
    }

    @Test
    void perfilDevuelveRolYMiembro() throws Exception {
        String token = login("ana_t", "Ana123*");
        HttpResponse<String> response = get("/auth/perfil", token);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"usuario\":\"ana_t\"").contains("\"rol\":\"MEMBER\"");
    }

    @Test
    void escenario12_crearSedeSinNombreEs400() throws Exception {
        String token = login("admin_t", "Admin123*");
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(url("/api/sedes")))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"ciudad\":\"Bucaramanga\",\"direccion\":\"Calle 9\",\"horaApertura\":\"07:00\",\"horaCierre\":\"20:00\"}")));
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("\"codigo\":\"VALIDATION\"");
    }

    @Test
    void escenario14_filtrarMiembrosSuspendidos() throws Exception {
        String token = login("admin_t", "Admin123*");
        HttpResponse<String> response = get("/api/miembros?estado=SUSPENDED", token);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Jorge Test").doesNotContain("Ana Test");
    }
}
