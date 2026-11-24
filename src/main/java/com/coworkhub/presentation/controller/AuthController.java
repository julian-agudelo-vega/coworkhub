package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.PerfilResponse;
import com.coworkhub.business.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticación", description = "Inicio de sesión y datos del usuario actual (RF-11, RF-14)")
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Usuario actual", description = "Devuelve usuario, rol y miembroId del usuario autenticado.")
    @GetMapping("/perfil")
    public PerfilResponse perfil(Authentication authentication) {
        return authService.perfil(authentication.getName());
    }
}
