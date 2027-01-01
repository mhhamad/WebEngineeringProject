package dev.webEng.project1.Services;

import java.util.List;
import java.util.Objects;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.Strategy.ResourceSearchStrategy;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResourceSearchService {

    private final ResourceRepository repository;

    // Spring fills this list with EVERY class that implements ResourceSearchStrategy.
    // Adding a new strategy = a new @Component class, with no change in this file.
    private final List<ResourceSearchStrategy> strategies;

    /** Search as a given role: filters chosen by the user + what this role is allowed to see. */
    public List<Resource> search(ResourceSearchCriteria criteria, Role role) {
        return repository.findAll(buildFilters(criteria).and(visibilityFor(role)));
    }

    /** One resource. If this role may not see it, it is "not found", the same as one that does not exist. */
    public Resource findVisible(Long id, Role role) {
        Specification<Resource> byId = (root, query, cb) -> cb.equal(root.get("id"), id);
        return repository.findOne(byId.and(visibilityFor(role)))
                .orElseThrow(() -> Errors.notFound("Resource", id));
    }

    // Combine every strategy with AND. A strategy returns null when it has nothing to filter on.
    private Specification<Resource> buildFilters(ResourceSearchCriteria criteria) {
        return Specification.allOf(strategies.stream()
                .map(strategy -> strategy.build(criteria))
                .filter(Objects::nonNull)
                .toList());
    }

    /**
     * Who may see what (not a search criterion, so it is not a Strategy):
     * - STUDENT        : only studentAccessible resources, never INACTIVE
     * - FACULTY_MEMBER : every resource except INACTIVE
     * - LAB_ADMIN / SYSTEM_ADMIN : everything
     */
    private Specification<Resource> visibilityFor(Role role) {
        return (root, query, cb) -> {
            if (role.isAdmin()) {
                return cb.conjunction();
            }
            Predicate notInactive = cb.notEqual(root.get("status"), ResourceStatus.INACTIVE);
            if (role == Role.FACULTY_MEMBER) {
                return notInactive;
            }
            return cb.and(notInactive, cb.isTrue(root.get("studentAccessible")));
        };
    }
}
