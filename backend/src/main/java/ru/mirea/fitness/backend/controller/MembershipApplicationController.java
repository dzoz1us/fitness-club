
package ru.mirea.fitness.backend.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ru.mirea.fitness.backend.dto.MembershipApplicationRequest;
import ru.mirea.fitness.backend.dto.MembershipApplicationResponse;
import ru.mirea.fitness.backend.service.MembershipApplicationService;

import java.util.List;

@RestController
@RequestMapping("/api/membership-applications")
public class MembershipApplicationController {

    private final MembershipApplicationService service;

    public MembershipApplicationController(
            MembershipApplicationService service
    ) {
        this.service = service;
    }

    @GetMapping
    public Page<MembershipApplicationResponse> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String membershipType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return service.search(
                search,
                clientId,
                status,
                membershipType,
                page,
                size,
                sortBy,
                direction
        );
    }

    @GetMapping("/archived")
    public List<MembershipApplicationResponse> getArchived() {
        return service.getArchived();
    }

    @GetMapping("/{id}")
    public MembershipApplicationResponse getById(
            @PathVariable Long id
    ) {
        return service.getById(id);
    }

    @GetMapping("/client/{clientId}")
    public List<MembershipApplicationResponse> getByClientId(
            @PathVariable Long clientId
    ) {
        return service.getByClientId(clientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipApplicationResponse create(
            @Valid @RequestBody MembershipApplicationRequest request
    ) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public MembershipApplicationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MembershipApplicationRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(
            @PathVariable Long id
    ) {
        service.archive(id);
    }

    @PatchMapping("/{id}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restore(
            @PathVariable Long id
    ) {
        service.restore(id);
    }

    @DeleteMapping("/{id}/permanent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void permanentlyDelete(
            @PathVariable Long id
    ) {
        service.permanentlyDelete(id);
    }
}
