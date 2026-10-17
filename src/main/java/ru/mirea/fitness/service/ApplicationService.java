package ru.mirea.fitness.service;

import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.exception.EntityNotFoundException;
import ru.mirea.fitness.model.*;
import ru.mirea.fitness.repository.ApplicationRepository;
import ru.mirea.fitness.repository.ClientRepository;
import ru.mirea.fitness.util.Validator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ApplicationService {
    private final ApplicationRepository appRepo;
    private final ClientRepository clientRepo;

    public ApplicationService(ApplicationRepository appRepo, ClientRepository clientRepo) {
        this.appRepo = appRepo;
        this.clientRepo = clientRepo;
    }

    public MembershipApplication create(Long clientId, MembershipType type,
                                        BigDecimal price, LocalDate startDate, String comment) {
        if (clientId == null) {
            throw new BusinessException("ID клиента обязателен");
        }
        if (!clientRepo.findById(clientId).isPresent()) {
            throw new BusinessException("Клиент #" + clientId + " не существует");
        }
        if (type == null) {
            throw new BusinessException("Тип абонемента обязателен");
        }
        Validator.validatePrice(price);
        Validator.validateStartDate(startDate);
        Validator.validateComment(comment);

        MembershipApplication a = new MembershipApplication();
        a.setClientId(clientId);
        a.setType(type);
        a.setStatus(ApplicationStatus.NEW);
        a.setPrice(price);
        a.setStartDate(startDate);
        a.setComment(comment == null ? null : comment.trim());
        return appRepo.save(a);
    }

    public void update(Long id, MembershipType type, BigDecimal price,
                       LocalDate startDate, String comment) {
        MembershipApplication a = appRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка #" + id + " не найдена"));
        if (a.getStatus() == ApplicationStatus.COMPLETED
                || a.getStatus() == ApplicationStatus.CANCELLED) {
            throw new BusinessException("Нельзя редактировать заявку в статусе "
                    + a.getStatus().getTitle());
        }
        if (type == null) {
            throw new BusinessException("Тип абонемента обязателен");
        }
        Validator.validatePrice(price);
        Validator.validateStartDate(startDate);
        Validator.validateComment(comment);

        a.setType(type);
        a.setPrice(price);
        a.setStartDate(startDate);
        a.setComment(comment == null ? null : comment.trim());
        appRepo.update(a);
    }

    public void changeStatus(Long id, ApplicationStatus next) {
        MembershipApplication a = appRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка #" + id + " не найдена"));
        if (next == null) {
            throw new BusinessException("Новый статус обязателен");
        }
        if (!a.getStatus().canTransitionTo(next)) {
            throw new BusinessException("Недопустимый переход "
                    + a.getStatus().getTitle() + " -> " + next.getTitle());
        }
        appRepo.updateStatus(id, next);
    }

    public void delete(Long id) {
        if (!appRepo.findById(id).isPresent()) {
            throw new EntityNotFoundException("Заявка #" + id + " не найдена");
        }
        appRepo.deleteById(id);
    }

    public MembershipApplication getById(Long id) {
        return appRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка #" + id + " не найдена"));
    }

    public List<MembershipApplication> findAll()                 { return appRepo.findAll(); }
    public List<MembershipApplication> searchByClientName(String q)
                                                                 { return appRepo.searchByClientName(q); }
    public List<MembershipApplication> filterByStatus(ApplicationStatus s)
                                                                 { return appRepo.findByStatus(s); }
    public List<MembershipApplication> filterByType(MembershipType t)
                                                                 { return appRepo.findByType(t); }
    public List<MembershipApplication> sortByCreatedAt(boolean asc)
                                                                 { return appRepo.sortByCreatedAt(asc); }
    public List<MembershipApplication> sortByPrice(boolean asc)  { return appRepo.sortByPrice(asc); }
}