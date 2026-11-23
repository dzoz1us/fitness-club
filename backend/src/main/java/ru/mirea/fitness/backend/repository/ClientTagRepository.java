package ru.mirea.fitness.backend.repository;

import ru.mirea.fitness.backend.entity.ClientTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientTagRepository extends JpaRepository<ClientTag, Long> {

    List<ClientTag> findByClientIdOrderByNameAsc(Long clientId);

    Optional<ClientTag> findByClientIdAndNameIgnoreCase(Long clientId, String name);

    boolean existsByClientIdAndNameIgnoreCase(Long clientId, String name);

    Optional<ClientTag> findByIdAndClientId(Long id, Long clientId);
}