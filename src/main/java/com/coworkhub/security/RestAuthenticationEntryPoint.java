package com.coworkhub.security;

import com.coworkhub.presentation.advice.ErrorCodes;
import com.coworkhub.presentation.advice.ErrorResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 401 con el cuerpo de error único. Los errores de los filtros de seguridad no pasan por
 * el @RestControllerAdvice, por eso se escriben aquí.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErrorResponseFactory errors;

    public RestAuthenticationEntryPoint(ErrorResponseFactory errors) {
        this.errors = errors;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(errors.toJson(
                "Se requiere autenticación: falta el token, o es inválido o está vencido", ErrorCodes.UNAUTHORIZED));
    }
}
