package ru.mirea.fitness.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AppUserEnabledRequest(
        @NotNull Boolean enabled
) {
}