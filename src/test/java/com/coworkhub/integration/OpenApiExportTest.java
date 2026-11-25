package com.coworkhub.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exporta la especificación OpenAPI a docs/openapi.json cada vez que se ejecutan las pruebas,
 * así el archivo entregado siempre coincide con el código.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "springdoc.writer-with-default-pretty-printer=true")
class OpenApiExportTest {

    @Autowired
    private Environment environment;

    @Test
    void exportaDocsOpenapiJson() throws Exception {
        String url = "http://localhost:" + environment.getProperty("local.server.port") + "/v3/api-docs";
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(url)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"openapi\"").contains("/api/reservas").contains("bearerAuth");

        Path output = Path.of("docs", "openapi.json");
        Files.createDirectories(output.getParent());
        Files.writeString(output, response.body(), StandardCharsets.UTF_8);
        assertThat(Files.size(output)).isGreaterThan(1000);
    }
}
