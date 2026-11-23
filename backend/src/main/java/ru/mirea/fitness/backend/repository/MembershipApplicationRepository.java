package ru.mirea.fitness.backend.repository;

import ru.mirea.fitness.backend.entity.MembershipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MembershipApplicationRepository
        extends JpaRepository<MembershipApplication, Long>,
                JpaSpecificationExecutor<MembershipApplication> {

    List<MembershipApplication> findByClientId(Long clientId);

    List<MembershipApplication> findByStatus(String status);

    boolean existsByClientId(Long clientId);

    List<MembershipApplication> findByArchivedFalse();

    List<MembershipApplication> findByArchivedTrue();
}
