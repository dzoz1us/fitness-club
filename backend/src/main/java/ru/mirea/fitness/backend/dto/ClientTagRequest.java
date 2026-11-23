package ru.mirea.fitness.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClientTagRequest {

    @NotBlank(message = "Название тега не должно быть пустым")
    @Size(max = 50, message = "Название тега не должно превышать 50 символов")
    private String name;

    public ClientTagRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}