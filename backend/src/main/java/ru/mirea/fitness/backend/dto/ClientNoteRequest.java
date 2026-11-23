package ru.mirea.fitness.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClientNoteRequest {

    @NotBlank(message = "Текст заметки не должен быть пустым")
    @Size(max = 10000, message = "Заметка не должна превышать 10000 символов")
    private String content;

    public ClientNoteRequest() {
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}