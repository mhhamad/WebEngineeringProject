package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.forbidden;
import static dev.webEng.project1.Services.Errors.notFound;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.factory.ResourceFactory;
import lombok.RequiredArgsConstructor;

/**
 * Resource management for administrators
 * - SYSTEM_ADMIN manages every resource
 * - LAB_ADMIN manages only the resources of their own department
 * The checks are here (not only in the controller) so every caller gets them
 */
@Service
@RequiredArgsConstructor
public class ResourceAdminService {

    private final ResourceRepository resourceRepository;
    private final FacultyAndDepartmentService facultyService;
    private final ReservationRepository reservationRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;
    private final ResourceCategoryService categoryService;

    /** All resources the administrator may manage */
    public List<Resource> getResources(User actor) {
        if (actor.getRole() == Role.SYSTEM_ADMIN) {
            return resourceRepository.findAll();
        }
        Department department = actor.getDepartment();
        requireCanManage(actor, department);
        return resourceRepository.findByDepartmentId(department.getId());
    }

    /** One resource, only if the administrator may manage it */
    public Resource getResource(User actor, Long resourceId) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> notFound("Resource", resourceId));
        requireCanManage(actor, resource.getDepartment());
        return resource;
    }

    @Transactional
    public Resource createResource(User actor, ResourceRequest request) {
        Department department = requireDepartment(actor, request.getDepartmentId());
        // the Factory Method pattern builds the right subclass for the type
        Resource resource = ResourceFactory.forType(request.getType()).createResource(request, department);
        return save(resource, request);
    }

    @Transactional
    public Resource updateResource(User actor, Long resourceId, ResourceRequest request) {
        Resource resource = getResource(actor, resourceId);
        Department department = requireDepartment(actor, request.getDepartmentId());
        ResourceFactory.forType(resource.getType()).fill(resource, request, department);
        return save(resource, request);
    }

    /**
     * A resource that was never reserved and has no maintenance is really deleted (returns true)
     * Otherwise it is only set to INACTIVE, so its reservation history is kept (returns false)
     */
    @Transactional
    public boolean deleteResource(User actor, Long resourceId) {
        resourceRepository.lockById(resourceId); // nobody can reserve it while we decide
        Resource resource = getResource(actor, resourceId);
        if (reservationRepository.existsByResourceId(resourceId)
                || maintenanceRepository.existsByResourceId(resourceId)) {
            resource.setStatus(ResourceStatus.INACTIVE);
            return false;
        }
        resourceRepository.delete(resource);
        return true;
    }

    @Transactional
    public Resource changeStatus(User actor, Long resourceId, ResourceStatus status) {
        Resource resource = getResource(actor, resourceId);
        resource.setStatus(status);
        return resource;
    }

    // ==================== helpers ====================

    /** Saves and flushes now, so a duplicate lab number / room number / serial number is reported as 409 */
    private Resource save(Resource resource, ResourceRequest request) {
        resource.setCategory(request.getCategoryId() == null
                ? null : categoryService.requireCategory(request.getCategoryId()));
        try {
            return resourceRepository.saveAndFlush(resource);
        } catch (DataIntegrityViolationException e) {
            throw conflict("A resource with the same lab number, room number or serial number already exists");
        }
    }

    /** A department the administrator may put a resource in */
    private Department requireDepartment(User actor, Long departmentId) {
        Department department = facultyService.requireDepartment(departmentId);
        requireCanManage(actor, department);
        return department;
    }

    /** SYSTEM_ADMIN: any department. LAB_ADMIN: only their own. Nobody else. Used for reservations too */
    static void requireCanManage(User actor, Department department) {
        boolean allowed = actor.getRole() == Role.SYSTEM_ADMIN
                || actor.getRole() == Role.LAB_ADMIN && actor.getDepartment().getId().equals(department.getId());
        if (!allowed) {
            throw forbidden("You can only manage resources of your own department");
        }
    }
}
