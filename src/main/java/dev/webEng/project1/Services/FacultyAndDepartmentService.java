package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.notFound;
import static dev.webEng.project1.Services.Errors.requireName;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Faculty;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.FacultyRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacultyAndDepartmentService {

    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;

    // ==================== faculties ====================

    public List<Faculty> getFaculties() {
        return facultyRepository.findAll();
    }

    @Transactional
    public Faculty createFaculty(String name) {
        name = requireName(name);
        if (facultyRepository.existsByNameIgnoreCase(name)) {
            throw conflict("Faculty already exists");
        }
        Faculty faculty = new Faculty();
        faculty.setName(name);
        return facultyRepository.save(faculty);
    }

    @Transactional
    public void updateFaculty(Long facultyId, String name) {
        Faculty faculty = requireFaculty(facultyId);
        name = requireName(name);
        if (facultyRepository.existsByNameIgnoreCaseAndIdNot(name, facultyId)) {
            throw conflict("Faculty already exists");
        }
        faculty.setName(name);
    }

    @Transactional
    public void deleteFaculty(Long facultyId) {
        try {
            facultyRepository.delete(requireFaculty(facultyId));
            facultyRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw conflict("This faculty has departments and cannot be deleted");
        }
    }

    // ==================== departments ====================

    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department createDepartment(String name, Long facultyId) {
        name = requireName(name);
        Faculty faculty = requireFaculty(facultyId);
        if (departmentRepository.existsByFacultyIdAndNameIgnoreCase(facultyId, name)) {
            throw conflict("Department already exists in this faculty");
        }
        Department department = new Department();
        department.setName(name);
        department.setFaculty(faculty);
        return departmentRepository.save(department);
    }

    @Transactional
    public void updateDepartment(Long departmentId, String name, Long facultyId) {
        Department department = requireDepartment(departmentId);
        name = requireName(name);
        Faculty faculty = requireFaculty(facultyId);
        if (departmentRepository.existsByFacultyIdAndNameIgnoreCaseAndIdNot(facultyId, name, departmentId)) {
            throw conflict("Department already exists in this faculty");
        }
        department.setName(name);
        department.setFaculty(faculty);
    }

    @Transactional
    public void deleteDepartment(Long departmentId) {
        try {
            departmentRepository.delete(requireDepartment(departmentId));
            departmentRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw conflict("This department has users or resources and cannot be deleted");
        }
    }

    // ==================== helpers ====================

    private Faculty requireFaculty(Long facultyId) {
        return facultyRepository.findById(facultyId)
                .orElseThrow(() -> notFound("Faculty", facultyId));
    }

    public Department requireDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> notFound("Department", departmentId));
    }
}
