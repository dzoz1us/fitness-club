package ru.mirea.fitness.backend.service;

import ru.mirea.fitness.backend.dto.AuditLogResponse;
import ru.mirea.fitness.backend.entity.AuditLog;
import ru.mirea.fitness.backend.repository.AuditLogRepository;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(
            String username,
            String action,
            String entityType,
            Long entityId,
            String method,
            String path,
            boolean success,
            String correlationId
    ) {
        AuditLog log = new AuditLog();

        log.setUsername(username);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setRequestMethod(method);
        log.setRequestPath(path);
        log.setSuccess(success);
        log.setCorrelationId(correlationId);

        repository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> search(
            String username,
            String action,
            String entityType,
            Long entityId,
            Boolean success,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            int page,
            int size
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "page не может быть меньше 0"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "size должен быть от 1 до 100"
            );
        }

        if (fromDate != null
                && toDate != null
                && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "fromDate не может быть позже toDate"
            );
        }

        String normalizedUsername = blankToNull(username);
        String normalizedAction = blankToNull(action);
        String normalizedEntityType = blankToNull(entityType);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<AuditLog> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (normalizedUsername != null) {
                        predicates.add(
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("username")
                                        ),
                                        "%"
                                                + normalizedUsername
                                                .toLowerCase(Locale.ROOT)
                                                + "%"
                                )
                        );
                    }

                    if (normalizedAction != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("action"),
                                        normalizedAction
                                )
                        );
                    }

                    if (normalizedEntityType != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        criteriaBuilder.lower(
                                                root.get("entityType")
                                        ),
                                        normalizedEntityType
                                                .toLowerCase(Locale.ROOT)
                                )
                        );
                    }

                    if (entityId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("entityId"),
                                        entityId
                                )
                        );
                    }

                    if (success != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("success"),
                                        success
                                )
                        );
                    }

                    if (fromDate != null) {
                        predicates.add(
                                criteriaBuilder.greaterThanOrEqualTo(
                                        root.get("createdAt"),
                                        fromDate
                                )
                        );
                    }

                    if (toDate != null) {
                        predicates.add(
                                criteriaBuilder.lessThanOrEqualTo(
                                        root.get("createdAt"),
                                        toDate
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        return repository.findAll(specification, pageable)
                .map(AuditLogResponse::new);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}