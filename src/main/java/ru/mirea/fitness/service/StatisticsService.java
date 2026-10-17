package ru.mirea.fitness.service;

import ru.mirea.fitness.model.ApplicationStatus;
import ru.mirea.fitness.model.MembershipApplication;
import ru.mirea.fitness.repository.ApplicationRepository;
import ru.mirea.fitness.repository.ClientRepository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatisticsService {
    private final ClientRepository clientRepo;
    private final ApplicationRepository appRepo;

    public StatisticsService(ClientRepository c, ApplicationRepository a) {
        this.clientRepo = c;
        this.appRepo = a;
    }

    public Map<String, String> collect() {
        Map<String, String> stats = new LinkedHashMap<>();

        long clients = clientRepo.count();
        long apps = appRepo.count();
        long newApps = appRepo.countByStatus(ApplicationStatus.NEW);
        long approved = appRepo.countByStatus(ApplicationStatus.APPROVED);
        long completed = appRepo.countByStatus(ApplicationStatus.COMPLETED);
        long cancelled = appRepo.countByStatus(ApplicationStatus.CANCELLED);
        long rejected = appRepo.countByStatus(ApplicationStatus.REJECTED);

        BigDecimal approvedSum = appRepo.findAll().stream()
                .filter(a -> a.getStatus() == ApplicationStatus.APPROVED
                          || a.getStatus() == ApplicationStatus.COMPLETED)
                .map(MembershipApplication::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("Всего клиентов",          String.valueOf(clients));
        stats.put("Всего заявок",            String.valueOf(apps));
        stats.put("Новых заявок",            String.valueOf(newApps));
        stats.put("Одобренных",              String.valueOf(approved));
        stats.put("Завершённых",             String.valueOf(completed));
        stats.put("Отменённых",              String.valueOf(cancelled));
        stats.put("Отклонённых",             String.valueOf(rejected));
        stats.put("Сумма одобренных/завершённых, руб", approvedSum.toPlainString());
        return stats;
    }
}