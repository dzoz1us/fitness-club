package ru.mirea.fitness.service;

import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.exception.EntityNotFoundException;
import ru.mirea.fitness.model.*;
import ru.mirea.fitness.repository.ApplicationRepository;
import ru.mirea.fitness.repository.ClientRepository;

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
        if (!clientRepo.findById(clientId).isPresent())
            throw new BusinessException("Клиент #" + clientId + " не существует");
        if (type == null)
            throw new BusinessException("Тип абонемента обязателен");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Цена должна быть больше 0");
        if (startDate == null || startDate.isBefore(LocalDate.now()))
            throw new BusinessException("Дата начала не может быть в прошлом");

        MembershipApplication a = new MembershipApplication();
        a.setClientId(clientId);
        a.setType(type);
        a.setStatus(ApplicationStatus.NEW);
        a.setPrice(price);
        a.setStartDate(startDate);
        a.setComment(comment);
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
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Цена должна быть больше 0");
        if (startDate == null || startDate.isBefore(LocalDate.now()))
            throw new BusinessException("Дата начала не может быть в прошлом");
        a.setType(type);
        a.setPrice(price);
        a.setStartDate(startDate);
        a.setComment(comment);
        appRepo.update(a);
    }

    public void changeStatus(Long id, ApplicationStatus next) {
        MembershipApplication a = appRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка #" + id + " не найдена"));
        if (!a.getStatus().canTransitionTo(next)) {
            throw new BusinessException("Недопустимый переход "
                    + a.getStatus().getTitle() + " -> " + next.getTitle());
        }
        appRepo.updateStatus(id, next);
    }

    public void delete(Long id) {
        if (!appRepo.findById(id).isPresent())
            throw new EntityNotFoundException("Заявка #" + id + " не найдена");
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