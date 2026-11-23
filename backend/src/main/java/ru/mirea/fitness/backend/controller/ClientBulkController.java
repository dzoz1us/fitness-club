package ru.mirea.fitness.backend.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import ru.mirea.fitness.backend.dto.BulkClientRequest;
import ru.mirea.fitness.backend.dto.BulkClientResponse;
import ru.mirea.fitness.backend.service.ClientBulkService;

@RestController
@RequestMapping("/api/clients/bulk")
public class ClientBulkController {

    private final ClientBulkService clientBulkService;

    public ClientBulkController(ClientBulkService clientBulkService) {
        this.clientBulkService = clientBulkService;
    }

    @PostMapping("/archive")
    public BulkClientResponse archiveClients(
            @Valid @RequestBody BulkClientRequest request
    ) {
        return clientBulkService.archiveClients(request);
    }

    @PostMapping("/restore")
    public BulkClientResponse restoreClients(
            @Valid @RequestBody BulkClientRequest request
    ) {
        return clientBulkService.restoreClients(request);
    }
}