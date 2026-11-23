package ru.mirea.fitness.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.fitness.backend.dto.ClientAnalyticsResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.repository.ClientRepository;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@Transactional(readOnly = true)
public class ClientAnalyticsService {

    private final ClientRepository clientRepository;

    public ClientAnalyticsService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public ClientAnalyticsResponse getClientAnalytics() {
        List<Client> activeClients =
                clientRepository.findByArchivedFalse();

        List<Client> archivedClients =
                clientRepository.findByArchivedTrue();

        Map<String, Long> clientsByStatus = new TreeMap<>();

        long totalVisits = 0;

        for (Client client : activeClients) {
            String status = client.getClientStatus();

            if (status == null || status.isBlank()) {
                status = "UNKNOWN";
            }

            clientsByStatus.merge(status, 1L, Long::sum);

            if (client.getTotalVisits() != null) {
                totalVisits += client.getTotalVisits();
            }
        }

        double averageVisits = activeClients.isEmpty()
                ? 0.0
                : (double) totalVisits / activeClients.size();

        averageVisits = Math.round(averageVisits * 100.0) / 100.0;

        return new ClientAnalyticsResponse(
                activeClients.size(),
                archivedClients.size(),
                clientsByStatus,
                totalVisits,
                averageVisits
        );
    }
}