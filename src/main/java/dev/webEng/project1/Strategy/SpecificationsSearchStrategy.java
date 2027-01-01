package dev.webEng.project1.Strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.ScientificEquipment;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/**
 * Equipment-specifications filter,
 * The text is split into words: EVERY word must appear (case-insensitive) in at least
 * one of the searchable fields of the SAME resource :
 *   - computer workstation : specifications, installedSoftware, operatingSystem
 *   - scientific equipment : model, serialNumber, usageInstructions, requiredTraining
 * Laboratories and meeting rooms have no such fields, so they never match this filter
 */
@Component
public class SpecificationsSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        String text = criteria.getSpecifications();
        if (text == null || text.isBlank()) {
            return null; // no condition
        }
        String[] words = text.trim().toLowerCase().split("\\s+");
        return matches(ComputerWorkstation.class, words, "specifications", "installedSoftware", "operatingSystem")
                .or(matches(ScientificEquipment.class, words,
                        "model", "serialNumber", "usageInstructions", "requiredTraining"));
    }

    /** exists (a row of this type with the same id, where every word is in one of the fields) */
    private <T extends Resource> Specification<Resource> matches(Class<T> type, String[] words, String... fields) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<T> typed = subquery.from(type);
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(cb.equal(typed.get("id"), root.get("id")));
            for (String word : words) {
                conditions.add(cb.or(Stream.of(fields)
                        .map(field -> cb.like(cb.lower(typed.get(field)), "%" + word + "%"))
                        .toArray(Predicate[]::new)));
            }
            subquery.select(typed.get("id")).where(conditions.toArray(new Predicate[0]));
            return cb.exists(subquery);
        };
    }
}
