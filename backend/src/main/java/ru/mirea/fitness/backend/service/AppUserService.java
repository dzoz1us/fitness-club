package ru.mirea.fitness.backend.service;

import ru.mirea.fitness.backend.dto.AppUserCreateRequest;
import ru.mirea.fitness.backend.dto.AppUserEnabledRequest;
import ru.mirea.fitness.backend.dto.AppUserResponse;
import ru.mirea.fitness.backend.dto.AppUserUpdateRequest;
import ru.mirea.fitness.backend.entity.AppUser;
import ru.mirea.fitness.backend.repository.AppUserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class AppUserService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AppUserResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppUserResponse findById(Long id) {
        return toResponse(getUser(id));
    }

    @Transactional(readOnly = true)
    public AppUserResponse findByUsername(String username) {
        return repository.findByUsernameIgnoreCase(username)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public AppUserResponse create(AppUserCreateRequest request) {
        if (repository.existsByUsernameIgnoreCase(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEnabled(true);

        return toResponse(repository.save(user));
    }

    @Transactional
    public AppUserResponse update(
            Long id,
            AppUserUpdateRequest request
    ) {
        AppUser user = getUser(id);

        repository.findByUsernameIgnoreCase(request.username())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Username already exists"
                    );
                });

        repository.findByEmailIgnoreCase(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Email already exists"
                    );
                });

        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());

        return toResponse(repository.save(user));
    }

    @Transactional
    public AppUserResponse updateEnabled(
            Long id,
            AppUserEnabledRequest request
    ) {
        AppUser user = getUser(id);
        user.setEnabled(request.enabled());

        return toResponse(repository.save(user));
    }

    private AppUser getUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private AppUserResponse toResponse(AppUser user) {
        return new AppUserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}