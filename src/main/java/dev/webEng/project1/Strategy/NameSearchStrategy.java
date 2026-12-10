package dev.webEng.project1.Strategy;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.DTO.ResourceSearchCriteria;
import dev.webEng.project1.Models.Resource;
@Component
public class NameSearchStrategy implements ResourceSearchStrategy{
    
    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        // TODO Auto-generated method stub

        // equal select * from ResourceModel where name not NULL and name = criteria.getName()
        return (root,query,cb)->{
            if(criteria.getName() == null || criteria.getName().isBlank()){
                return null;
            }
            return cb.like(root.get("name"), "%" + criteria.getName()+ "%");
        };
    }
    
}
