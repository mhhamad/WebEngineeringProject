package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.DTO.ResourceSearchCriteria;
import dev.webEng.project1.Models.Resource;

@Component
public interface ResourceSearchStrategy {
    public Specification<Resource> build(ResourceSearchCriteria criteria);
}
