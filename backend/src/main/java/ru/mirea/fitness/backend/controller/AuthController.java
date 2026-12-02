package ru.mirea.fitness.backend.controller;

import ru.mirea.fitness.backend.dto.AuthResponse;
import ru.mirea.fitness.backend.dto.AppUserResponse;
import ru.mirea.fitness.backend.service.AppUserService;
import ru.mirea.fitness.backend.dto.LoginRequest;
import ru.mirea.fitness.backend.dto.LogoutRequest;
import ru.mirea.fitness.backend.dto.RefreshRequest;
import ru.mirea.fitness.backend.service.AuthService;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final AppUserService userService;

    public AuthController(AuthService authService, AppUserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping("/me")
    public AppUserResponse me(Principal principal) {
        return userService.findByUsername(principal.getName());
    }

    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @SecurityRequirements
    @PostMapping("/refresh")
    public AuthResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        return authService.refresh(request.refreshToken());
    }

    @SecurityRequirements
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        authService.logout(request.refreshToken());

        return Map.of("message", "Logged out successfully");
    }
}