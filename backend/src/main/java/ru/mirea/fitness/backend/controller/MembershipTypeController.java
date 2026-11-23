package ru.mirea.fitness.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mirea.fitness.backend.entity.MembershipType;
import ru.mirea.fitness.backend.repository.MembershipTypeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/membership-types")
public class MembershipTypeController {

    private final MembershipTypeRepository repository;

    public MembershipTypeController(MembershipTypeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MembershipType> getAll() {
        return repository.findByActiveTrue();
    }
}