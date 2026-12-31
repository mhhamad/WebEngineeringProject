package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

/** Rule: the resource has exactly the selected type (LABORATORY, WORKSTATION, ...) */
@Component
public class TypeSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        return (root, query, cb) -> {
            if (criteria.getType() == null) {
                return null; // no condition
            }
            // type = 'LABORATORY'
            return cb.equal(root.get("type"), criteria.getType());
        };
    }
}
