package ru.mirea.fitness.repository;

import ru.mirea.fitness.model.Client;
import java.util.List;
import java.util.Optional;

public interface ClientRepository {
    Client save(Client client);
    Optional<Client> findById(Long id);
    List<Client> findAll();
    List<Client> searchByName(String query);
    List<Client> searchByEmail(String query);
    boolean update(Client client);
    boolean deleteById(Long id);
    boolean existsByEmail(String email);
    long count();
}