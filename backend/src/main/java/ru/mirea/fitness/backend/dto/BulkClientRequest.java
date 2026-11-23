package ru.mirea.fitness.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class BulkClientRequest {

    @NotEmpty(message = "Необходимо указать хотя бы одного клиента")
    @Size(max = 500, message = "За один запрос можно обработать не более 500 клиентов")
    private List<@NotNull @Positive Long> clientIds;

    public BulkClientRequest() {
    }

    public List<Long> getClientIds() {
        return clientIds;
    }

    public void setClientIds(List<Long> clientIds) {
        this.clientIds = clientIds;
    }
}