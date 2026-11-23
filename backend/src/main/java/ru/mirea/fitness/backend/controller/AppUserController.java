package ru.mirea.fitness.backend.controller;

import ru.mirea.fitness.backend.dto.AppUserCreateRequest;
import ru.mirea.fitness.backend.dto.AppUserEnabledRequest;
import ru.mirea.fitness.backend.dto.AppUserResponse;
import ru.mirea.fitness.backend.dto.AppUserUpdateRequest;
import ru.mirea.fitness.backend.service.AppUserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService service;

    public AppUserController(AppUserService service) {
        this.service = service;
    }

    @GetMapping
    public List<AppUserResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public AppUserResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppUserResponse create(
            @Valid @RequestBody AppUserCreateRequest request
    ) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AppUserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AppUserUpdateRequest request
    ) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/enabled")
    public AppUserResponse updateEnabled(
            @PathVariable Long id,
            @Valid @RequestBody AppUserEnabledRequest request
    ) {
        return service.updateEnabled(id, request);
    }
}