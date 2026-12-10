package dev.webEng.project1.Repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import dev.webEng.project1.Models.Resource;

@Repository
public interface ResourseRepo extends JpaRepository<Resource, Long>,JpaSpecificationExecutor<Resource>  {
    

}
