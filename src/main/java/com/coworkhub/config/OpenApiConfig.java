package com.coworkhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

/**
 * Documentación OpenAPI: grupos, esquema de seguridad Bearer (botón Authorize)
 * y respuestas de error comunes con el cuerpo de error único.
 * Swagger UI: http://localhost:8080/doc/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";
    private static final String ERROR_SCHEMA = "ErrorResponse";
    private static final Set<String> PUBLIC_PATHS = Set.of("/auth/login");

    @Bean
    public OpenAPI coworkHubOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("CoWorkHub API")
                        .version("1.0.0")
                        .description("""
                                API REST para la gestión de una red de coworking: sedes, salas, equipamiento, \
                                servicios adicionales, planes, miembros y reservas.

                                **Cómo probar:** ejecute `POST /auth/login` con un usuario de prueba, copie el `token` \
                                y péguelo en el botón **Authorize**.

                                Usuarios: `admin / Admin123*`, `recepcion / Recepcion123*`, `ana / Ana123*`, \
                                `carlos / Carlos123*`.""")
                        .contact(new Contact().name("Achinti Morales").email("achintimorales@gmail.com")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")))
                .components(new Components()
                        .addSecuritySchemes(BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token obtenido en POST /auth/login. Vence en 60 minutos."))
                        .addSchemas(ERROR_SCHEMA, errorSchema()))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }

    // ---------- Grupos ----------

    @Bean
    public GroupedOpenApi allGroup() {
        return GroupedOpenApi.builder().group("0-todo").displayName("Toda la API").pathsToMatch("/**").build();
    }

    @Bean
    public GroupedOpenApi authGroup() {
        return GroupedOpenApi.builder().group("1-autenticacion").displayName("Autenticación")
                .pathsToMatch("/auth/**").build();
    }

    @Bean
    public GroupedOpenApi catalogGroup() {
        return GroupedOpenApi.builder().group("2-catalogos").displayName("Catálogos")
                .pathsToMatch("/api/sedes/**", "/api/salas/**", "/api/equipamientos/**",
                        "/api/servicios-adicionales/**", "/api/planes/**")
                .build();
    }

    @Bean
    public GroupedOpenApi memberGroup() {
        return GroupedOpenApi.builder().group("3-miembros").displayName("Miembros")
                .pathsToMatch("/api/miembros/**").build();
    }

    @Bean
    public GroupedOpenApi bookingGroup() {
        return GroupedOpenApi.builder().group("4-reservas").displayName("Disponibilidad y reservas")
                .pathsToMatch("/api/disponibilidad/**", "/api/reservas/**").build();
    }

    // ---------- Respuestas de error comunes ----------

    /** Agrega a cada operación las respuestas de error que puede devolver, con ejemplo. */
    @Bean
    public GlobalOpenApiCustomizer errorResponsesCustomizer() {
        return openApi -> {
            if (openApi.getComponents() != null && openApi.getComponents().getSchemas() != null) {
                openApi.getComponents().getSchemas().putIfAbsent(ERROR_SCHEMA, errorSchema());
            }
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
                if (operation.getResponses() == null) {
                    operation.setResponses(new ApiResponses());
                }
                ApiResponses responses = operation.getResponses();
                boolean publicPath = PUBLIC_PATHS.contains(path);
                boolean hasId = path.contains("{");
                boolean writes = method != PathItem.HttpMethod.GET;
                if (writes || path.startsWith("/api/disponibilidad") || path.startsWith("/api/reservas")
                        || path.startsWith("/api/miembros")) {
                    addError(responses, "400", "Datos faltantes o con formato inválido",
                            "nombre: El nombre es obligatorio", "VALIDATION");
                }
                if (!publicPath) {
                    addError(responses, "401", "Sin token, o con un token alterado o vencido",
                            "Se requiere un token válido", "UNAUTHORIZED");
                    addError(responses, "403", "El usuario no tiene permiso",
                            "No tiene permiso para realizar esta operación", "RN-13");
                }
                if (hasId) {
                    addError(responses, "404", "El recurso no existe", "La sala con id 99 no existe", "NOT_FOUND");
                }
                if (writes && !publicPath) {
                    addError(responses, "409", "Se viola una regla de negocio o hay un duplicado",
                            "La sala ya está reservada en ese horario", "RN-01");
                }
                fixDeleteResponse(operation, method);
            }));
        };
    }

    /** DELETE responde 200 sin cuerpo. */
    private static void fixDeleteResponse(Operation operation, PathItem.HttpMethod method) {
        if (method == PathItem.HttpMethod.DELETE && operation.getResponses().get("200") != null) {
            operation.getResponses().get("200").setContent(null);
            operation.getResponses().get("200").setDescription("Eliminado (sin cuerpo)");
        }
    }

    private static void addError(ApiResponses responses, String status, String description, String message,
                                 String code) {
        if (responses.containsKey(status)) {
            return;
        }
        Example example = new Example().value(
                "{\"error\": \"" + message + "\", \"codigo\": \"" + code + "\", \"timestamp\": \"2030-06-03T13:00:00Z\"}");
        MediaType mediaType = new MediaType()
                .schema(new Schema<>().$ref("#/components/schemas/" + ERROR_SCHEMA))
                .addExamples(code, example);
        responses.addApiResponse(status, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", mediaType)));
    }

    private static Schema<?> errorSchema() {
        return new ObjectSchema()
                .description("Cuerpo único de error")
                .addProperty("error", new StringSchema().example("La sala ya está reservada en ese horario"))
                .addProperty("codigo", new StringSchema().example("RN-01")
                        .description("Regla violada (RN-xx) o tipo de error"))
                .addProperty("timestamp", new StringSchema().example("2030-06-03T13:00:00Z"));
    }
}
