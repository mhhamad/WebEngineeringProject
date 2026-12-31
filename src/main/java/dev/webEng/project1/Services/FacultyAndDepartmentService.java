package dev.webEng.project1.Services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.DepartmentRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Faculty;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.FacultyRepository;

@Service
public class FacultyAndDepartmentService {

    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;

    public FacultyAndDepartmentService(FacultyRepository facultyRepository, DepartmentRepository departmentRepository) {
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<Faculty> getFaculties() {
        return facultyRepository.findAll();
    }

    private Faculty requireFaculty(Long facultyId) {// utility method
        return facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Faculty not found with id: " + facultyId));
    }

    public List<Department> getFacultyDepartments(Long facultyId) {
        requireFaculty(facultyId);
        return departmentRepository.findByFacultyId(facultyId);
    }

    @Transactional
    public Faculty createFaculty(String name) {
        name = name.trim();

        if (facultyRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Faculty already exists");
        }

        Faculty faculty = new Faculty();
        faculty.setName(name);
        return facultyRepository.save(faculty);
    }

    @Transactional
    public Faculty updateFaculty(Long facultyId, String name) {
        Faculty faculty = requireFaculty(facultyId);
        name = name.trim();

        if (facultyRepository.existsByNameIgnoreCaseAndIdNot(name, facultyId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Faculty already exists");
        }

        faculty.setName(name);
        return facultyRepository.save(faculty);
    }

    @Transactional
    public void deleteFaculty(Long facultyId) {
        Faculty faculty = requireFaculty(facultyId);
        facultyRepository.delete(faculty);
    }

    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department createDepartment(DepartmentRequest request) {
        Faculty faculty = requireFaculty(request.facultyId());
        String name = request.name().trim();

        if (departmentRepository.existsByFacultyIdAndNameIgnoreCase(faculty.getId(), name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department already exists in this faculty");
        }

        Department department = new Department();
        department.setName(name);
        department.setFaculty(faculty);
        return departmentRepository.save(department);
    }

    private Department requireDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found with id: " + departmentId));
    }

    @Transactional
    public Department updateDepartment(Long departmentId, DepartmentRequest request) {
        Department department = requireDepartment(departmentId);
        Faculty faculty = requireFaculty(request.facultyId());
        String name = request.name().trim();

        if (departmentRepository.existsByFacultyIdAndNameIgnoreCaseAndIdNot(
                faculty.getId(), name, departmentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department already exists in this faculty");
        }

        department.setName(name);
        department.setFaculty(faculty);
        return departmentRepository.save(department);
    }

    @Transactional
    public void deleteDepartment(Long departmentId) {
        Department department = requireDepartment(departmentId);
        departmentRepository.delete(department);
    }

}
