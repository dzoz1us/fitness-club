package ru.mirea.fitness.backend.controller;

import ru.mirea.fitness.backend.dto.AuthResponse;
import ru.mirea.fitness.backend.dto.LoginRequest;
import ru.mirea.fitness.backend.dto.LogoutRequest;
import ru.mirea.fitness.backend.dto.RefreshRequest;
import ru.mirea.fitness.backend.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        authService.logout(request.refreshToken());

        return Map.of("message", "Logged out successfully");
    }
}