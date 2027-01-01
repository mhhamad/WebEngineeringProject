package dev.webEng.project1.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.ResourceCategory;

public interface ResourceCategoryRepository extends JpaRepository<ResourceCategory, Long> {

    List<ResourceCategory> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
