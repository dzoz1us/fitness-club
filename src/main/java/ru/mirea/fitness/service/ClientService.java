package ru.mirea.fitness.service;

import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.exception.EntityNotFoundException;
import ru.mirea.fitness.model.Client;
import ru.mirea.fitness.repository.ClientRepository;
import ru.mirea.fitness.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClientService {
    private final ClientRepository repo;

    public ClientService(ClientRepository repo) {
        this.repo = repo;
    }

    public Client create(String fullName, String email, String phone, LocalDate birthDate) {
        Validator.validateFullName(fullName);
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Validator.validateBirthDate(birthDate);

        String normalizedEmail = email.trim().toLowerCase();
        if (repo.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Клиент с email " + normalizedEmail + " уже существует");
        }

        Client c = new Client();
        c.setFullName(normalizeName(fullName));
        c.setEmail(normalizedEmail);
        c.setPhone(phone.trim());
        c.setBirthDate(birthDate);
        return repo.save(c);
    }

    public void update(Long id, String fullName, String email, String phone, LocalDate birthDate) {
        Client existing = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Клиент #" + id + " не найден"));

        Validator.validateFullName(fullName);
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Validator.validateBirthDate(birthDate);

        String normalizedEmail = email.trim().toLowerCase();
        if (!existing.getEmail().equalsIgnoreCase(normalizedEmail)
                && repo.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Email " + normalizedEmail + " уже занят другим клиентом");
        }
        existing.setFullName(normalizeName(fullName));
        existing.setEmail(normalizedEmail);
        existing.setPhone(phone.trim());
        existing.setBirthDate(birthDate);
        repo.update(existing);
    }

    public void delete(Long id) {
        if (!repo.findById(id).isPresent()) {
            throw new EntityNotFoundException("Клиент #" + id + " не найден");
        }
        repo.deleteById(id);
    }

    public Client getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Клиент #" + id + " не найден"));
    }

    public Optional<Client> tryGet(Long id) { return repo.findById(id); }

    public List<Client> findAll()               { return repo.findAll(); }
    public List<Client> searchByName(String q)  { return repo.searchByName(q); }
    public List<Client> searchByEmail(String q) { return repo.searchByEmail(q); }
    public long count()                         { return repo.count(); }
    public boolean emailExists(String email)    { return repo.existsByEmail(email); }

    private String normalizeName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase());
        }
        return sb.toString();
    }
}