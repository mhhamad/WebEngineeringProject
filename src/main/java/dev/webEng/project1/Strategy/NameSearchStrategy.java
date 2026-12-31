package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

/** Rule: the resource name contains the typed text (case insensitive) */
@Component
public class NameSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        return (root, query, cb) -> {
            String name = criteria.getName();
            if (name == null || name.isBlank()) {
                return null; // no condition: this rule does not filter anything
            }
            // lower(name) like '%text%'  (lower() so "lab" also finds "Lab 101")
            return cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%");
        };
    }
}
