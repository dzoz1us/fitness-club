package ru.mirea.fitness.backend.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ApplicationAnalyticsResponse(
        long activeApplications,
        long archivedApplications,
        Map<String, Long> applicationsByStatus,
        Map<String, Long> applicationsByMembershipType,
        BigDecimal totalRequestedAmount
) {
}