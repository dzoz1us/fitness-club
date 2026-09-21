package ru.mirea.fitness.repository;

import ru.mirea.fitness.model.ApplicationStatus;
import ru.mirea.fitness.model.MembershipApplication;
import ru.mirea.fitness.model.MembershipType;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository {
    MembershipApplication save(MembershipApplication a);
    Optional<MembershipApplication> findById(Long id);
    List<MembershipApplication> findAll();
    List<MembershipApplication> searchByClientName(String query);
    List<MembershipApplication> findByStatus(ApplicationStatus status);
    List<MembershipApplication> findByType(MembershipType type);
    List<MembershipApplication> sortByCreatedAt(boolean asc);
    List<MembershipApplication> sortByPrice(boolean asc);
    boolean update(MembershipApplication a);
    boolean updateStatus(Long id, ApplicationStatus status);
    boolean deleteById(Long id);
    long count();
    long countByStatus(ApplicationStatus status);
}