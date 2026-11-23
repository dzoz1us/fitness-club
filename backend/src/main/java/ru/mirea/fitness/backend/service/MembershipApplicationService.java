
package ru.mirea.fitness.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ru.mirea.fitness.backend.dto.MembershipApplicationRequest;
import ru.mirea.fitness.backend.dto.MembershipApplicationResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.entity.MembershipApplication;
import ru.mirea.fitness.backend.entity.MembershipType;
import ru.mirea.fitness.backend.repository.ClientRepository;
import ru.mirea.fitness.backend.repository.MembershipApplicationRepository;
import ru.mirea.fitness.backend.repository.MembershipTypeRepository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class MembershipApplicationService {

    private final MembershipApplicationRepository repository;
    private final ClientRepository clientRepository;
    private final MembershipTypeRepository typeRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "status",
            "membershipType",
            "price",
            "startDate",
            "createdAt"
    );

    public MembershipApplicationService(
            MembershipApplicationRepository repository,
            ClientRepository clientRepository,
            MembershipTypeRepository typeRepository
    ) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.typeRepository = typeRepository;
    }

    public Page<MembershipApplicationResponse> search(
            String search,
            Long clientId,
            String status,
            String membershipType,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Номер страницы не может быть отрицательным"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Размер страницы должен быть от 1 до 100"
            );
        }

        String sortField = sortBy == null || sortBy.isBlank()
                ? "id"
                : sortBy.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Недопустимое поле сортировки"
            );
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(
                    direction == null || direction.isBlank()
                            ? "DESC"
                            : direction
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Направление сортировки должно быть ASC или DESC"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortField)
        );

        Specification<MembershipApplication> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.isFalse(root.get("archived"));

        if (clientId != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("client").get("id"),
                                    clientId
                            )
            );
        }

        if (status != null && !status.isBlank()) {
            String normalizedStatus = status.trim()
                    .toUpperCase(Locale.ROOT);

            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("status"),
                                    normalizedStatus
                            )
            );
        }

        if (membershipType != null && !membershipType.isBlank()) {
            String normalizedType = membershipType.trim()
                    .toUpperCase(Locale.ROOT);

            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("membershipType"),
                                    normalizedType
                            )
            );
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%"
                    + search.trim().toLowerCase(Locale.ROOT)
                    + "%";

            specification = specification.and(
                    (root, query, criteriaBuilder) -> {
                        Join<MembershipApplication, Client> client =
                                root.join("client", JoinType.LEFT);

                        return criteriaBuilder.or(
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                client.get("fullName")
                                        ),
                                        pattern
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("comment")
                                        ),
                                        pattern
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("status")
                                        ),
                                        pattern
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("membershipType")
                                        ),
                                        pattern
                                )
                        );
                    }
            );
        }

        return repository.findAll(specification, pageable)
                .map(this::toResponse);
    }

    public List<MembershipApplicationResponse> getAll() {
        return repository.findAll()
                .stream()
                .filter(application ->
                        !Boolean.TRUE.equals(application.getArchived()))
                .map(this::toResponse)
                .toList();
    }

    public List<MembershipApplicationResponse> getArchived() {
        return repository.findAll()
                .stream()
                .filter(application ->
                        Boolean.TRUE.equals(application.getArchived()))
                .map(this::toResponse)
                .toList();
    }

    public MembershipApplicationResponse getById(Long id) {
        MembershipApplication application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"
                ));

        if (Boolean.TRUE.equals(application.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Заявка находится в архиве"
            );
        }

        return toResponse(application);
    }

    public List<MembershipApplicationResponse> getByClientId(
            Long clientId
    ) {
        return repository.findByClientId(clientId)
                .stream()
                .filter(application ->
                        !Boolean.TRUE.equals(application.getArchived()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MembershipApplicationResponse create(
            MembershipApplicationRequest request
    ) {
        MembershipApplication application = new MembershipApplication();
        applyRequest(application, request);
        application.setArchived(false);

        MembershipApplication saved = repository.saveAndFlush(application);
        return toResponse(saved);
    }

    @Transactional
    public MembershipApplicationResponse update(
            Long id,
            MembershipApplicationRequest request
    ) {
        MembershipApplication application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"
                ));

        if (Boolean.TRUE.equals(application.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Нельзя изменить архивную заявку"
            );
        }

        applyRequest(application, request);

        MembershipApplication saved = repository.saveAndFlush(application);
        return toResponse(saved);
    }

    @Transactional
    public void archive(Long id) {
        MembershipApplication application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"
                ));

        if (Boolean.TRUE.equals(application.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Заявка уже находится в архиве"
            );
        }

        application.setArchived(true);
        repository.saveAndFlush(application);
    }

    @Transactional
    public void restore(Long id) {
        MembershipApplication application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"
                ));

        if (!Boolean.TRUE.equals(application.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Заявка не находится в архиве"
            );
        }

        application.setArchived(false);
        repository.saveAndFlush(application);
    }

    @Transactional
    public void permanentlyDelete(Long id) {
        MembershipApplication application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"
                ));

        if (!Boolean.TRUE.equals(application.getArchived())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Для окончательного удаления сначала архивируйте заявку"
            );
        }

        repository.delete(application);
        repository.flush();
    }

    private void applyRequest(
            MembershipApplication application,
            MembershipApplicationRequest request
    ) {
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                ));

        if (client.getArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Нельзя создать заявку для архивного клиента"
            );
        }

        String typeCode = request.membershipType()
                .trim()
                .toUpperCase(Locale.ROOT);

        MembershipType type = typeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Тип абонемента не найден: " + typeCode
                ));

        if (!type.getActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Тип абонемента неактивен"
            );
        }

        String status = request.status()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!List.of(
                "NEW",
                "APPROVED",
                "REJECTED",
                "CANCELLED",
                "COMPLETED"
        ).contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Недопустимый статус заявки"
            );
        }

        application.setClient(client);
        application.setMembershipType(typeCode);
        application.setStatus(status);
        application.setPrice(request.price());
        application.setStartDate(request.startDate());
        application.setComment(request.comment());
    }

    private MembershipApplicationResponse toResponse(
            MembershipApplication application
    ) {
        String typeCode = application.getMembershipType();

        MembershipType type = typeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тип абонемента не найден: " + typeCode
                ));

        Client client = application.getClient();

        return new MembershipApplicationResponse(
                application.getId(),
                client.getId(),
                client.getFullName(),
                typeCode,
                type.getName(),
                type.getDescription(),
                type.getDurationMonths(),
                type.getActive(),
                application.getStatus(),
                application.getPrice(),
                application.getStartDate(),
                application.getCreatedAt(),
                application.getComment()
        );
    }
}
