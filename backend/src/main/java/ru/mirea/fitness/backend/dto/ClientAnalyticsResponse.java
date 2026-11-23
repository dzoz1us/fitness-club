package ru.mirea.fitness.backend.dto;

import java.util.Map;

public record ClientAnalyticsResponse(
        long activeClients,
        long archivedClients,
        Map<String, Long> activeClientsByStatus,
        long totalVisits,
        double averageVisitsPerActiveClient
) {
}