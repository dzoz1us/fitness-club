package ru.mirea.fitness.android.model;

public class Client {

    private Long id;
    private String clientUuid;
    private String clientCode;
    private String fullName;
    private String email;
    private String phone;
    private String birthDate;
    private String clientStatus;
    private Integer totalVisits;
    private Boolean marketingConsent;
    private String engagementLevel;
    private String createdAt;
    private String updatedAt;
    private Long version;
    private Boolean archived;

    public Long getId() {
        return id;
    }

    public String getClientUuid() {
        return clientUuid;
    }

    public String getClientCode() {
        return clientCode;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getClientStatus() {
        return clientStatus;
    }

    public Integer getTotalVisits() {
        return totalVisits;
    }

    public Boolean getMarketingConsent() {
        return marketingConsent;
    }

    public String getEngagementLevel() {
        return engagementLevel;
    }

    public Long getVersion() {
        return version;
    }

    public Boolean getArchived() {
        return archived;
    }
}
