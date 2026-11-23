package ru.mirea.fitness.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import ru.mirea.fitness.backend.dto.BulkClientRequest;
import ru.mirea.fitness.backend.dto.BulkClientResponse;
import ru.mirea.fitness.backend.repository.ClientBulkRepository;

import java.util.LinkedHashSet;
import java.util.List;

@Service
public class ClientBulkService {

    private final ClientBulkRepository clientBulkRepository;

    public ClientBulkService(ClientBulkRepository clientBulkRepository) {
        this.clientBulkRepository = clientBulkRepository;
    }

    @Transactional
    public BulkClientResponse archiveClients(BulkClientRequest request) {
        List<Long> clientIds = validateAndPrepareIds(request);

        int processed = clientBulkRepository.archiveClients(clientIds);

        return new BulkClientResponse(
                clientIds.size(),
                processed,
                "Массовое архивирование завершено"
        );
    }

    @Transactional
    public BulkClientResponse restoreClients(BulkClientRequest request) {
        List<Long> clientIds = validateAndPrepareIds(request);

        int processed = clientBulkRepository.restoreClients(clientIds);

        return new BulkClientResponse(
                clientIds.size(),
                processed,
                "Массовое восстановление завершено"
        );
    }

    private List<Long> validateAndPrepareIds(BulkClientRequest request) {
        if (request == null || request.getClientIds() == null
                || request.getClientIds().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Необходимо указать хотя бы одного клиента"
            );
        }

        if (request.getClientIds().size() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "За один запрос можно обработать не более 500 клиентов"
            );
        }

        for (Long id : request.getClientIds()) {
            if (id == null || id <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "ID клиентов должны быть положительными числами"
                );
            }
        }

        return List.copyOf(new LinkedHashSet<>(request.getClientIds()));
    }
}