package ru.mirea.fitness.android.model;

public class AuditLog {

    private Long id;
    private String username;
    private String action;
    private String entityType;
    private Long entityId;
    private String requestMethod;
    private String requestPath;
    private boolean success;
    private String correlationId;
    private String createdAt;

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getEntityType() {
        return entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
