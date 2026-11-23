package ru.mirea.fitness.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mirea.fitness.backend.dto.ClientTagRequest;
import ru.mirea.fitness.backend.dto.ClientTagResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.entity.ClientTag;
import ru.mirea.fitness.backend.repository.ClientRepository;
import ru.mirea.fitness.backend.repository.ClientTagRepository;

import java.util.List;

@Service
public class ClientTagService {

    private final ClientRepository clientRepository;
    private final ClientTagRepository clientTagRepository;

    public ClientTagService(
            ClientRepository clientRepository,
            ClientTagRepository clientTagRepository
    ) {
        this.clientRepository = clientRepository;
        this.clientTagRepository = clientTagRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientTagResponse> getClientTags(Long clientId) {
        checkClientExists(clientId);

        return clientTagRepository
                .findByClientIdOrderByNameAsc(clientId)
                .stream()
                .map(ClientTagResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ClientTagResponse addTag(Long clientId, ClientTagRequest request) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                ));

        String name = request.getName().trim();

        if (name.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Название тега не должно быть пустым"
            );
        }

        if (name.length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Название тега не должно превышать 50 символов"
            );
        }

        if (clientTagRepository.existsByClientIdAndNameIgnoreCase(clientId, name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "У этого клиента уже есть такой тег"
            );
        }

        ClientTag tag = new ClientTag();
        tag.setClient(client);
        tag.setName(name);

        ClientTag savedTag = clientTagRepository.save(tag);

        return ClientTagResponse.fromEntity(savedTag);
    }

    @Transactional
    public void deleteTag(Long clientId, Long tagId) {
        ClientTag tag = clientTagRepository
                .findByIdAndClientId(tagId, clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тег клиента не найден"
                ));

        clientTagRepository.delete(tag);
    }

    private void checkClientExists(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Клиент не найден"
            );
        }
    }
}