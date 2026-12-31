package dev.webEng.project1.Controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.DTO.DepartmentRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Faculty;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class FacultyAndDepartmentController {

    private final FacultyAndDepartmentService facultyService;

    public FacultyAndDepartmentController(FacultyAndDepartmentService facultyService) {
        this.facultyService = facultyService;
    }

    // ==================== FACULTIES ====================

    @GetMapping("/faculties")
    public ResponseEntity<List<Faculty>> getFaculties() {
        // Access: Public
        // Purpose: List all faculties
        return ResponseEntity.ok(facultyService.getFaculties());
    }

    @GetMapping("/faculties/{facultyId}/departments")
    public ResponseEntity<List<Department>> getFacultyDepartments(@PathVariable Long facultyId) {
        // Access: Public
        // Purpose: List departments of a specific faculty
        return ResponseEntity.ok(facultyService.getFacultyDepartments(facultyId));
    }

    @PostMapping("/faculties")
    public ResponseEntity<Faculty> createFaculty(@RequestBody String name) {
        // Access: System Admin
        // Purpose: Create a new faculty
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Faculty faculty = facultyService.createFaculty(name);
        return ResponseEntity.created(URI.create("/api/faculties/" + faculty.getId())).body(faculty);
    }

    @PatchMapping("/faculties/{facultyId}")
    public ResponseEntity<Faculty> updateFaculty(
            @PathVariable Long facultyId,
            @RequestBody String name) {
        // Access: System Admin
        // Purpose: Update an existing faculty
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(facultyService.updateFaculty(facultyId, name));
    }

    @DeleteMapping("/faculties/{facultyId}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long facultyId) {
        // Access: System Admin
        // Purpose: Delete a faculty
        facultyService.deleteFaculty(facultyId);
        return ResponseEntity.noContent().build();
    }


    // ==================== DEPARTMENTS ====================

    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getDepartments() {
        // Access: System Admin
        // Purpose: List all departments
        return ResponseEntity.ok(facultyService.getDepartments());
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        // Access: System Admin
        // Purpose: Create a new department
        Department department = facultyService.createDepartment(request);
        return ResponseEntity.created(URI.create("/api/departments/" + department.getId())).body(department);
    }

    @PatchMapping("/departments/{departmentId}")
    public ResponseEntity<Department> updateDepartment(
            @PathVariable Long departmentId,
            @Valid @RequestBody DepartmentRequest request) {
        // Access: System Admin
        // Purpose: Update an existing department
        return ResponseEntity.ok(facultyService.updateDepartment(departmentId, request));
    }

    @DeleteMapping("/departments/{departmentId}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long departmentId) {
        // Access: System Admin
        // Purpose: Delete a department
        facultyService.deleteDepartment(departmentId);
        return ResponseEntity.noContent().build();
    }
}