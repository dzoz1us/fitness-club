package ru.mirea.fitness.service;

import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.exception.EntityNotFoundException;
import ru.mirea.fitness.model.Client;
import ru.mirea.fitness.repository.ClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClientService {
    private final ClientRepository repo;

    public ClientService(ClientRepository repo) {
        this.repo = repo;
    }

    public Client create(String fullName, String email, String phone, LocalDate birthDate) {
        validate(fullName, email, phone, birthDate);
        if (repo.existsByEmail(email)) {
            throw new BusinessException("Клиент с email " + email + " уже существует");
        }
        Client c = new Client();
        c.setFullName(fullName.trim());
        c.setEmail(email.trim().toLowerCase());
        c.setPhone(phone.trim());
        c.setBirthDate(birthDate);
        return repo.save(c);
    }

    public void update(Long id, String fullName, String email, String phone, LocalDate birthDate) {
        Client existing = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Клиент #" + id + " не найден"));
        validate(fullName, email, phone, birthDate);

        // email меняется -> проверяем уникальность
        if (!existing.getEmail().equalsIgnoreCase(email) && repo.existsByEmail(email)) {
            throw new BusinessException("Email " + email + " уже занят другим клиентом");
        }
        existing.setFullName(fullName.trim());
        existing.setEmail(email.trim().toLowerCase());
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

    public List<Client> findAll()                      { return repo.findAll(); }
    public List<Client> searchByName(String q)         { return repo.searchByName(q); }
    public List<Client> searchByEmail(String q)        { return repo.searchByEmail(q); }
    public long count()                                { return repo.count(); }

    private void validate(String fullName, String email, String phone, LocalDate birthDate) {
        if (fullName == null || fullName.isBlank())
            throw new BusinessException("ФИО обязательно");
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new BusinessException("Некорректный email");
        if (phone == null || phone.isBlank())
            throw new BusinessException("Телефон обязателен");
        if (birthDate == null || birthDate.isAfter(LocalDate.now()))
            throw new BusinessException("Некорректная дата рождения");
    }
}