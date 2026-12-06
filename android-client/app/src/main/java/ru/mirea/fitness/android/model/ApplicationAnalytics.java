package ru.mirea.fitness.android.model;

import java.util.Map;
import java.math.BigDecimal;

public class ApplicationAnalytics {

    private long activeApplications;
    private long archivedApplications;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> applicationsByMembershipType;
    private BigDecimal totalRequestedAmount;

    public long getActiveApplications() {
        return activeApplications;
    }

    public long getArchivedApplications() {
        return archivedApplications;
    }

    public Map<String, Long> getApplicationsByStatus() {
        return applicationsByStatus;
    }

    public Map<String, Long> getApplicationsByMembershipType() {
        return applicationsByMembershipType;
    }

    public BigDecimal getTotalRequestedAmount() {
        return totalRequestedAmount;
    }
}
