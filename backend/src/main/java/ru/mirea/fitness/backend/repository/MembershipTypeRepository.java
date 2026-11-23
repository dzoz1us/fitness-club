package ru.mirea.fitness.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mirea.fitness.backend.entity.MembershipType;

import java.util.List;

public interface MembershipTypeRepository
        extends JpaRepository<MembershipType, String> {

    List<MembershipType> findByActiveTrue();
}