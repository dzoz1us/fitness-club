package ru.mirea.fitness.backend.service;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ru.mirea.fitness.backend.dto.ClientRequest;
import ru.mirea.fitness.backend.dto.ClientResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.repository.ClientRepository;
import ru.mirea.fitness.backend.repository.MembershipApplicationRepository;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final MembershipApplicationRepository membershipApplicationRepository;
    private final EntityManager entityManager;

    public ClientService(
            ClientRepository clientRepository,
            MembershipApplicationRepository membershipApplicationRepository,
            EntityManager entityManager
    ) {
        this.clientRepository = clientRepository;
        this.membershipApplicationRepository = membershipApplicationRepository;
        this.entityManager = entityManager;
    }

    public List<ClientResponse> getAll() {
        return clientRepository.findByArchivedFalse()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<ClientResponse> search(
        String search,
        String status,
        org.springframework.data.domain.Pageable pageable
    ) {
        if (search != null && !search.isBlank()) {
            String value = search.trim();

            if (value.contains("@")) {
                return clientRepository
                        .findByArchivedFalseAndEmailContainingIgnoreCase(value, pageable)
                        .map(this::toResponse);
            }

            if (value.matches("[+0-9()\\- ]+")) {
                return clientRepository
                        .findByArchivedFalseAndPhoneContaining(value, pageable)
                        .map(this::toResponse);
            }

        return clientRepository
                .findByArchivedFalseAndFullNameContainingIgnoreCase(value, pageable)
                .map(this::toResponse);
        }

        if (status != null && !status.isBlank()) {
            return clientRepository
                    .findByArchivedFalseAndClientStatus(status.trim().toUpperCase(), pageable)
                    .map(this::toResponse);
        }

        return clientRepository
                .findByArchivedFalse(pageable)
                .map(this::toResponse);
    }
    
    @Transactional(readOnly = true)
    public List<ClientResponse> getArchived() {
        return clientRepository.findByArchivedTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return toResponse(findClient(id));
    }

    public ClientResponse create(ClientRequest request) {
        if (clientRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Клиент с таким email уже существует"
            );
        }

        Client client = new Client();

        client.setClientStatus("ACTIVE");
        client.setTotalVisits(0);
        client.setMarketingConsent(false);
        client.setArchived(false);

        updateFields(client, request);

        Client savedClient = clientRepository.saveAndFlush(client);
        entityManager.refresh(savedClient);

        return toResponse(savedClient);
    }

    public ClientResponse update(Long id, ClientRequest request) {
        Client client = findClient(id);

        clientRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Этот email уже используется другим клиентом"
                    );
                });

        updateFields(client, request);

        Client savedClient = clientRepository.saveAndFlush(client);
        entityManager.refresh(savedClient);

        return toResponse(savedClient);
    }

    // Архивирование клиента без физического удаления записи
    public void archive(Long id) {
        Client client = findClient(id);

        if (!Boolean.TRUE.equals(client.getArchived())) {
            client.setArchived(true);
            saveAndRefresh(client);
        }
    }

    // Восстановление клиента из архива
    public ClientResponse restore(Long id) {
        Client client = findClient(id);

        if (Boolean.TRUE.equals(client.getArchived())) {
            client.setArchived(false);
            saveAndRefresh(client);
        }

        return toResponse(client);
    }

    // Физическое удаление клиента
    public void permanentDelete(Long id) {
        Client client = findClient(id);

        if (!Boolean.TRUE.equals(client.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Перед окончательным удалением клиента необходимо архивировать"
            );
        }

        if (membershipApplicationRepository.existsByClientId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Нельзя удалить клиента: у него есть заявки на абонементы"
            );
        }

        clientRepository.delete(client);
        clientRepository.flush();
    }

    private void saveAndRefresh(Client client) {
        Client savedClient = clientRepository.saveAndFlush(client);
        entityManager.refresh(savedClient);
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                ));
    }

    private void updateFields(Client client, ClientRequest request) {
        client.setFullName(request.fullName());
        client.setEmail(request.email());
        client.setPhone(request.phone());
        client.setBirthDate(request.birthDate());
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getClientUuid(),
                client.getClientCode(),
                client.getFullName(),
                client.getEmail(),
                client.getPhone(),
                client.getBirthDate(),
                client.getClientStatus(),
                client.getTotalVisits(),
                client.getMarketingConsent(),
                client.getEngagementLevel(),
                client.getCreatedAt(),
                client.getUpdatedAt(),
                client.getVersion(),
                client.getArchived()
        );
    }
}
