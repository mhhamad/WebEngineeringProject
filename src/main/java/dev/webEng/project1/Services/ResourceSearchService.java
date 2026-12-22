package dev.webEng.project1.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.Strategy.ResourceSearchStrategy;
import jakarta.persistence.criteria.Predicate;

@Service
public class ResourceSearchService {

    private final ResourceRepository repository;

    // Spring fills this list with EVERY class that implements ResourceSearchStrategy.
    // Adding a new strategy = a new @Component class, with no change in this file.
    private final List<ResourceSearchStrategy> strategies;

    public ResourceSearchService(ResourceRepository repository, List<ResourceSearchStrategy> strategies) {
        this.repository = repository;
        this.strategies = strategies;
    }

    /** Search as a given role: filters chosen by the user + what this role is allowed to see. */
    public List<Resource> search(ResourceSearchCriteria criteria, Role role) {
        return repository.findAll(buildFilters(criteria).and(visibilityFor(role)));
    }

    /** One resource by id, only if this role is allowed to see it. */
    public Optional<Resource> findVisible(Long id, Role role) {
        Specification<Resource> byId = (root, query, cb) -> cb.equal(root.get("id"), id);
        return repository.findOne(visibilityFor(role).and(byId));
    }

    /** NO visibility rule. For internal tests only, never expose this to users. */
    public List<Resource> search(ResourceSearchCriteria criteria) {
        return repository.findAll(buildFilters(criteria));
    }

    // Combine every strategy with AND. A strategy returns null when it has nothing to filter on.
    private Specification<Resource> buildFilters(ResourceSearchCriteria criteria) {
        Specification<Resource> spec = (root, query, cb) -> null; // matches everything
        for (ResourceSearchStrategy strategy : strategies) {
            Specification<Resource> part = strategy.build(criteria);
            if (part != null) {
                spec = spec.and(part);
            }
        }
        return spec;
    }

    /**
     * Who may see what (not a search criterion, so it is not a Strategy):
     * - STUDENT        : only studentAccessible resources, never INACTIVE
     * - FACULTY_MEMBER : every resource except INACTIVE
     * - LAB_ADMIN / SYSTEM_ADMIN : everything
     * An unknown (null) role gets the most restrictive rule.
     */
    private Specification<Resource> visibilityFor(Role role) {
        return (root, query, cb) -> {
            if (role == Role.LAB_ADMIN || role == Role.SYSTEM_ADMIN) {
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
