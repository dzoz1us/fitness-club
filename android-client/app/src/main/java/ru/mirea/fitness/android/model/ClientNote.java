package ru.mirea.fitness.android.model;

public class ClientNote {

    private Long id;
    private Long clientId;
    private String content;
    private String createdAt;
    private String updatedAt;

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
