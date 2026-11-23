package ru.mirea.fitness.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mirea.fitness.backend.dto.ClientNoteRequest;
import ru.mirea.fitness.backend.dto.ClientNoteResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.entity.ClientNote;
import ru.mirea.fitness.backend.repository.ClientNoteRepository;
import ru.mirea.fitness.backend.repository.ClientRepository;

import java.util.List;

@Service
public class ClientNoteService {

    private final ClientRepository clientRepository;
    private final ClientNoteRepository clientNoteRepository;

    public ClientNoteService(
            ClientRepository clientRepository,
            ClientNoteRepository clientNoteRepository
    ) {
        this.clientRepository = clientRepository;
        this.clientNoteRepository = clientNoteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientNoteResponse> getClientNotes(Long clientId) {
        checkClientExists(clientId);

        return clientNoteRepository
                .findByClientIdOrderByCreatedAtDesc(clientId)
                .stream()
                .map(ClientNoteResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ClientNoteResponse createNote(Long clientId, ClientNoteRequest request) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                ));

        String content = validateContent(request.getContent());

        ClientNote note = new ClientNote();
        note.setClient(client);
        note.setContent(content);

        ClientNote savedNote = clientNoteRepository.save(note);

        return ClientNoteResponse.fromEntity(savedNote);
    }

    @Transactional
    public ClientNoteResponse updateNote(
            Long clientId,
            Long noteId,
            ClientNoteRequest request
    ) {
        ClientNote note = clientNoteRepository
                .findByIdAndClientId(noteId, clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заметка клиента не найдена"
                ));

        note.setContent(validateContent(request.getContent()));

        ClientNote updatedNote = clientNoteRepository.save(note);

        return ClientNoteResponse.fromEntity(updatedNote);
    }

    @Transactional
    public void deleteNote(Long clientId, Long noteId) {
        ClientNote note = clientNoteRepository
                .findByIdAndClientId(noteId, clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заметка клиента не найдена"
                ));

        clientNoteRepository.delete(note);
    }

    private void checkClientExists(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Клиент не найден"
            );
        }
    }

    private String validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Текст заметки не должен быть пустым"
            );
        }

        String trimmedContent = content.trim();

        if (trimmedContent.length() > 10000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Заметка не должна превышать 10000 символов"
            );
        }

        return trimmedContent;
    }
}