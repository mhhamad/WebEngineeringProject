package dev.webEng.project1.Services;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.Strategy.ResourceSearchStrategy;

@Service
public class ResourceSearchService {
    
    private ResourceRepository repository ;
    private ResourceSearchStrategy strategy;

    public ResourceSearchService(ResourceRepository repository, ResourceSearchStrategy strategy) {
        this.repository = repository;
        this.strategy = strategy;
    }

    public List<Resource> search(ResourceSearchCriteria criteria){
        
        Specification<Resource> specification = Specification.where(strategy.build(criteria));

        return repository.findAll(specification);
    }
    


}
