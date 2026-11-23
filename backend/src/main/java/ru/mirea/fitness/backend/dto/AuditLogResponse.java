package ru.mirea.fitness.backend.dto;

import ru.mirea.fitness.backend.entity.AuditLog;

import java.time.LocalDateTime;

public class AuditLogResponse {

    private Long id;
    private String username;
    private String action;
    private String entityType;
    private Long entityId;
    private String requestMethod;
    private String requestPath;
    private boolean success;
    private String correlationId;
    private LocalDateTime createdAt;

    public AuditLogResponse(AuditLog log) {
        this.id = log.getId();
        this.username = log.getUsername();
        this.action = log.getAction();
        this.entityType = log.getEntityType();
        this.entityId = log.getEntityId();
        this.requestMethod = log.getRequestMethod();
        this.requestPath = log.getRequestPath();
        this.success = log.isSuccess();
        this.correlationId = log.getCorrelationId();
        this.createdAt = log.getCreatedAt();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public Long getEntityId() { return entityId; }
    public String getRequestMethod() { return requestMethod; }
    public String getRequestPath() { return requestPath; }
    public boolean isSuccess() { return success; }
    public String getCorrelationId() { return correlationId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}