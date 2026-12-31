package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;

import dev.webEng.project1.Models.Resource;

/**
 * The contract of the Strategy pattern
 * Every search rule (by name, by type, etc...) implements this one method
 * It does NOT run the query, It only describes the WHERE condition
 */
public interface ResourceSearchStrategy {

    /** Return the condition for this rule, or null when the criteria has nothing for it */
    Specification<Resource> build(ResourceSearchCriteria criteria);
}
