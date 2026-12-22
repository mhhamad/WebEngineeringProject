package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

/** Case-insensitive "contains" match on the resource location. */
@Component
public class LocationSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        String location = criteria.getLocation();
        if (location == null || location.isBlank()) {
            return null; // no condition
        }
        String pattern = "%" + location.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), pattern);
    }
}
