package ru.mirea.fitness.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MembershipApplicationResponse(
        Long id,
        Long clientId,
        String clientFullName,
        String membershipType,
        String membershipTypeName,
        String membershipTypeDescription,
        Integer durationMonths,
        Boolean membershipTypeActive,
        String status,
        BigDecimal price,
        LocalDate startDate,
        LocalDateTime createdAt,
        String comment
) {
}
