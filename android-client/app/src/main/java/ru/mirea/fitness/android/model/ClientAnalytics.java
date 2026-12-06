package ru.mirea.fitness.android.model;

import java.util.Map;

public class ClientAnalytics {

    private long activeClients;
    private long archivedClients;
    private Map<String, Long> activeClientsByStatus;
    private long totalVisits;
    private double averageVisitsPerActiveClient;

    public long getActiveClients() {
        return activeClients;
    }

    public long getArchivedClients() {
        return archivedClients;
    }

    public Map<String, Long> getActiveClientsByStatus() {
        return activeClientsByStatus;
    }

    public long getTotalVisits() {
        return totalVisits;
    }

    public double getAverageVisitsPerActiveClient() {
        return averageVisitsPerActiveClient;
    }
}
