package dev.webEng.project1.Strategy;

import java.util.ArrayList;
import java.util.List;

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
 * Each type is checked with an "exists" subquery, so the query stays valid with joined inheritance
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

        return (root, query, cb) -> {
            // --- computer workstations ---
            Subquery<Long> workstations = query.subquery(Long.class);
            Root<ComputerWorkstation> ws = workstations.from(ComputerWorkstation.class);
            List<Predicate> wsConditions = new ArrayList<>();
            wsConditions.add(cb.equal(ws.get("id"), root.get("id")));
            for (String word : words) {
                String p = "%" + word + "%";
                wsConditions.add(cb.or(
                        cb.like(cb.lower(ws.<String>get("specifications")), p),
                        cb.like(cb.lower(ws.<String>get("installedSoftware")), p),
                        cb.like(cb.lower(ws.<String>get("operatingSystem")), p)));
            }
            workstations.select(ws.<Long>get("id")).where(wsConditions.toArray(new Predicate[0]));

            // --- scientific equipment ---
            Subquery<Long> equipment = query.subquery(Long.class);
            Root<ScientificEquipment> eq = equipment.from(ScientificEquipment.class);
            List<Predicate> eqConditions = new ArrayList<>();
            eqConditions.add(cb.equal(eq.get("id"), root.get("id")));
            for (String word : words) {
                String p = "%" + word + "%";
                eqConditions.add(cb.or(
                        cb.like(cb.lower(eq.<String>get("model")), p),
                        cb.like(cb.lower(eq.<String>get("serialNumber")), p),
                        cb.like(cb.lower(eq.<String>get("usageInstructions")), p),
                        cb.like(cb.lower(eq.<String>get("requiredTraining")), p)));
            }
            equipment.select(eq.<Long>get("id")).where(eqConditions.toArray(new Predicate[0]));

            return cb.or(cb.exists(workstations), cb.exists(equipment));
        };
    }
}
