package ru.mirea.fitness.backend.dto;

import ru.mirea.fitness.backend.entity.UserRole;

import java.time.OffsetDateTime;

public record AppUserResponse(
        Long id,
        String username,
        String email,
        UserRole role,
        boolean enabled,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}