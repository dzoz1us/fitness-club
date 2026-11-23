package ru.mirea.fitness.backend.repository;

import ru.mirea.fitness.backend.entity.ClientNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientNoteRepository extends JpaRepository<ClientNote, Long> {

    List<ClientNote> findByClientIdOrderByCreatedAtDesc(Long clientId);

    Optional<ClientNote> findByIdAndClientId(Long id, Long clientId);
}