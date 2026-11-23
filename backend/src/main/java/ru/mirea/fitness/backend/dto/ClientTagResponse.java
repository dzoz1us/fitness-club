package ru.mirea.fitness.backend.dto;

import ru.mirea.fitness.backend.entity.ClientTag;

import java.time.LocalDateTime;

public class ClientTagResponse {

    private Long id;
    private Long clientId;
    private String name;
    private LocalDateTime createdAt;

    public ClientTagResponse() {
    }

    public ClientTagResponse(Long id, Long clientId, String name, LocalDateTime createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.name = name;
        this.createdAt = createdAt;
    }

    public static ClientTagResponse fromEntity(ClientTag tag) {
        return new ClientTagResponse(
                tag.getId(),
                tag.getClient().getId(),
                tag.getName(),
                tag.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}