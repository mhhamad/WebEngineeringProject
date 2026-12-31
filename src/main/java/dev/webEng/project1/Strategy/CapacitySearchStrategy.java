package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

/** Resources that can hold at least minCapacity people */
@Component
public class CapacitySearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        Integer min = criteria.getMinCapacity();
        if (min == null) {
            return null; // no condition
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("capacity"), min);
    }
}
