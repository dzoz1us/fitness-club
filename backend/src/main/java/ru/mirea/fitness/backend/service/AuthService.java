package ru.mirea.fitness.backend.service;

import ru.mirea.fitness.backend.dto.AuthResponse;
import ru.mirea.fitness.backend.dto.LoginRequest;
import ru.mirea.fitness.backend.entity.AppUser;
import ru.mirea.fitness.backend.entity.RefreshSession;
import ru.mirea.fitness.backend.repository.AppUserRepository;
import ru.mirea.fitness.backend.repository.RefreshSessionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final RefreshSessionRepository refreshRepository;
    private final JwtService jwtService;
    private final AppUserDetailsService userDetailsService;
    private final long refreshTokenDays;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            AuthenticationManager authenticationManager,
            AppUserRepository userRepository,
            RefreshSessionRepository refreshRepository,
            JwtService jwtService,
            AppUserDetailsService userDetailsService,
            @Value("${app.jwt.refresh-token-days:${app.jwt.refresh-days:14}}")
            long refreshTokenDays
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshRepository = refreshRepository;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        AppUser user = userRepository
                .findByUsernameIgnoreCase(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"
                ));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getUsername());

        String accessToken =
                jwtService.generateAccessToken(userDetails);

        String refreshToken = createRefreshSession(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpiresInSeconds()
        );
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshSession oldSession = refreshRepository
                .findByTokenHash(hashToken(rawRefreshToken))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));

        if (oldSession.getRevokedAt() != null
                || oldSession.getExpiresAt().isBefore(
                        OffsetDateTime.now()
                )
                || !oldSession.getUser().isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token expired or revoked"
            );
        }

        oldSession.setRevokedAt(OffsetDateTime.now());
        refreshRepository.save(oldSession);

        AppUser user = oldSession.getUser();

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getUsername());

        String accessToken =
                jwtService.generateAccessToken(userDetails);

        String newRefreshToken = createRefreshSession(user);

        return new AuthResponse(
                accessToken,
                newRefreshToken,
                "Bearer",
                jwtService.getAccessTokenExpiresInSeconds()
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshRepository.findByTokenHash(hashToken(rawRefreshToken))
                .ifPresent(session -> {
                    if (session.getRevokedAt() == null) {
                        session.setRevokedAt(OffsetDateTime.now());
                        refreshRepository.save(session);
                    }
                });
    }

    private String createRefreshSession(AppUser user) {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        RefreshSession session = new RefreshSession();
        session.setUser(user);
        session.setTokenHash(hashToken(rawToken));
        session.setExpiresAt(
                OffsetDateTime.now().plusDays(refreshTokenDays)
        );

        refreshRepository.save(session);

        return rawToken;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not hash refresh token",
                    exception
            );
        }
    }
}