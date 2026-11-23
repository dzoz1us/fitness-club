package ru.mirea.fitness.backend.dto;

import ru.mirea.fitness.backend.entity.ClientNote;

import java.time.LocalDateTime;

public class ClientNoteResponse {

    private Long id;
    private Long clientId;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ClientNoteResponse() {
    }

    public ClientNoteResponse(
            Long id,
            Long clientId,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.clientId = clientId;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ClientNoteResponse fromEntity(ClientNote note) {
        return new ClientNoteResponse(
                note.getId(),
                note.getClient().getId(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}