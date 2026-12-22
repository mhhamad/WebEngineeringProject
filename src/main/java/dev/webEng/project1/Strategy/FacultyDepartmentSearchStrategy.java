package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.Resource;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * Faculty and/or department filter
 * Resource -> department -> faculty are @ManyToOne links, so Hibernate
 * joins the tables for us when we walk the path with root.get(...).get(...)
 */
@Component
public class FacultyDepartmentSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        Long facultyId = criteria.getFacultyId();
        Long departmentId = criteria.getDepartmentId();
        if (facultyId == null && departmentId == null) {
            return null; // no condition
        }
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (facultyId != null) {
                predicates.add(cb.equal(root.get("department").get("faculty").get("id"), facultyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
