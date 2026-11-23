package ru.mirea.fitness.backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mirea.fitness.backend.dto.ClientNoteRequest;
import ru.mirea.fitness.backend.dto.ClientNoteResponse;
import ru.mirea.fitness.backend.service.ClientNoteService;

import java.util.List;

@RestController
@RequestMapping("/api/clients/{clientId}/notes")
public class ClientNoteController {

    private final ClientNoteService clientNoteService;

    public ClientNoteController(ClientNoteService clientNoteService) {
        this.clientNoteService = clientNoteService;
    }

    @GetMapping
    public List<ClientNoteResponse> getClientNotes(
            @PathVariable Long clientId
    ) {
        return clientNoteService.getClientNotes(clientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientNoteResponse createNote(
            @PathVariable Long clientId,
            @Valid @RequestBody ClientNoteRequest request
    ) {
        return clientNoteService.createNote(clientId, request);
    }

    @PutMapping("/{noteId}")
    public ClientNoteResponse updateNote(
            @PathVariable Long clientId,
            @PathVariable Long noteId,
            @Valid @RequestBody ClientNoteRequest request
    ) {
        return clientNoteService.updateNote(clientId, noteId, request);
    }

    @DeleteMapping("/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(
            @PathVariable Long clientId,
            @PathVariable Long noteId
    ) {
        clientNoteService.deleteNote(clientId, noteId);
    }
}