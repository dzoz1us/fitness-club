package ru.mirea.fitness.backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mirea.fitness.backend.dto.ClientTagRequest;
import ru.mirea.fitness.backend.dto.ClientTagResponse;
import ru.mirea.fitness.backend.service.ClientTagService;

import java.util.List;

@RestController
@RequestMapping("/api/clients/{clientId}/tags")
public class ClientTagController {

    private final ClientTagService clientTagService;

    public ClientTagController(ClientTagService clientTagService) {
        this.clientTagService = clientTagService;
    }

    @GetMapping
    public List<ClientTagResponse> getClientTags(
            @PathVariable Long clientId
    ) {
        return clientTagService.getClientTags(clientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientTagResponse addTag(
            @PathVariable Long clientId,
            @Valid @RequestBody ClientTagRequest request
    ) {
        return clientTagService.addTag(clientId, request);
    }

    @DeleteMapping("/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(
            @PathVariable Long clientId,
            @PathVariable Long tagId
    ) {
        clientTagService.deleteTag(clientId, tagId);
    }
}