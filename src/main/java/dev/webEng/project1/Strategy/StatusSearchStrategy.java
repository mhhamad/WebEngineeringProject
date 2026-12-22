package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

/** Availability filter: exact match on the resource status */
@Component
public class StatusSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        if (criteria.getStatus() == null) {
            return null; // no condition = all statuses
        }
        return (root, query, cb) -> cb.equal(root.get("status"), criteria.getStatus());
    }
}
