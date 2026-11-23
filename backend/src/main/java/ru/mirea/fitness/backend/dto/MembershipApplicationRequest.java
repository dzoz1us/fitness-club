package ru.mirea.fitness.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipApplicationRequest(
        @NotNull Long clientId,

        @NotBlank
        @Size(max = 30)
        String membershipType,

        @NotBlank
        String status,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal price,

        @NotNull
        LocalDate startDate,

        @Size(max = 1000)
        String comment
) {
}