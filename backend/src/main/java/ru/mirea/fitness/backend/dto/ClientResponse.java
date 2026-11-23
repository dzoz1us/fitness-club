package ru.mirea.fitness.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClientResponse(
        Long id,
        UUID clientUuid,
        String clientCode,
        String fullName,
        String email,
        String phone,
        LocalDate birthDate,
        String clientStatus,
        Integer totalVisits,
        Boolean marketingConsent,
        String engagementLevel,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long version,
        Boolean archived
) {
}