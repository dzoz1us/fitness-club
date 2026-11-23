package ru.mirea.fitness.backend.repository;

import ru.mirea.fitness.backend.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Client> findByArchivedFalse();

    List<Client> findByArchivedTrue();

    Page<Client> findByArchivedFalse(Pageable pageable);

    Page<Client> findByArchivedTrue(Pageable pageable);

    Page<Client> findByArchivedFalseAndFullNameContainingIgnoreCase(
            String fullName,
            Pageable pageable
    );

    Page<Client> findByArchivedFalseAndEmailContainingIgnoreCase(
            String email,
            Pageable pageable
    );

    Page<Client> findByArchivedFalseAndPhoneContaining(
            String phone,
            Pageable pageable
    );

    Page<Client> findByArchivedFalseAndClientStatus(
            String clientStatus,
            Pageable pageable
    );
}