package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByFacultyIdAndNameIgnoreCase(Long facultyId, String name);

    boolean existsByFacultyIdAndNameIgnoreCaseAndIdNot(Long facultyId, String name, Long id);
}
