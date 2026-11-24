package com.coworkhub.presentation.controller;

import com.coworkhub.business.dto.LoginRequest;
import com.coworkhub.business.dto.PerfilResponse;
import com.coworkhub.business.dto.TokenResponse;
import com.coworkhub.business.service.AuthService;
import com.coworkhub.security.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticación", description = "Inicio de sesión y datos del usuario actual (RF-11, RF-14)")
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @Operation(summary = "Inicia sesión", description = "Valida usuario y contraseña y devuelve un JWT que vence en 60 min.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Token emitido")
    @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return tokenService.generate(authService.autenticar(request));
    }

    @Operation(summary = "Usuario actual", description = "Devuelve usuario, rol y miembroId del usuario autenticado.")
    @GetMapping("/perfil")
    public PerfilResponse perfil(Authentication authentication) {
        return authService.perfil(authentication.getName());
    }
}
