package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.Faculty;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
