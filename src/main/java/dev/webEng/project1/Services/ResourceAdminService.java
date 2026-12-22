package dev.webEng.project1.Services;

import java.time.Duration;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.DTO.ResourceUtilizationResponse;
import dev.webEng.project1.DTO.ResourceUpdateRequest;
import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.MeetingRoom;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.ScientificEquipment;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.factory.ResourceFactory;

/**
 * Resource management for administrators
 * - SYSTEM_ADMIN manages every resource
 * - LAB_ADMIN manages only the resources of his own department
 * The checks are here (not only in the controller) so every caller gets them
 */
@Service
public class ResourceAdminService {

    private final ResourceRepository resourceRepository;
    private final DepartmentRepository departmentRepository;
    private final ResourceSearchService searchService;
    private final ReservationRepository reservationRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;

    public ResourceAdminService(ResourceRepository resourceRepository,
                                DepartmentRepository departmentRepository,
                                ResourceSearchService searchService,
                                ReservationRepository reservationRepository,
                                MaintenanceScheduleRepository maintenanceRepository) {
        this.resourceRepository = resourceRepository;
        this.departmentRepository = departmentRepository;
        this.searchService = searchService;
        this.reservationRepository = reservationRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    /** What a delete did: the resource is gone, or it was only made INACTIVE because it has a history */
    public enum DeleteOutcome { DELETED, DEACTIVATED }

    // ==================== read ====================

    /** All resources the admin may manage, optionally filtered (same filters as the public search) */
    @Transactional(readOnly = true)
    public List<Resource> getResources(User actor, ResourceSearchCriteria criteria) {
        requireManager(actor);
        if (actor.getRole() == Role.LAB_ADMIN) {
            criteria.setDepartmentId(actor.getDepartment().getId()); // own department only
        }
        return searchService.search(criteria, actor.getRole());
    }

    @Transactional(readOnly = true)
    public Resource getResource(User actor, Long resourceId) {
        requireManager(actor);
        Resource resource = requireResource(resourceId);
        requireCanManage(actor, resource.getDepartment().getId());
        return resource;
    }

    /** All reservations of one resource (its reservation history), newest start first */
    @Transactional(readOnly = true)
    public List<Reservation> getReservationHistory(User actor, Long resourceId) {
        Resource resource = getResource(actor, resourceId); // checks the role and the department
        return reservationRepository.findByResourceIdOrderByStartTimeDesc(resource.getId());
    }

    /** Utilization of one resource: reservations per status and the hours it is reserved */
    @Transactional(readOnly = true)
    public ResourceUtilizationResponse getUtilization(User actor, Long resourceId) {
        Resource resource = getResource(actor, resourceId);
        List<Reservation> reservations = reservationRepository.findByResourceIdOrderByStartTimeDesc(resourceId);

        Map<ReservationStatus, Long> byStatus = new EnumMap<>(ReservationStatus.class);
        for (ReservationStatus s : ReservationStatus.values()) {
            byStatus.put(s, 0L);
        }
        long reservedMinutes = 0;
        for (Reservation r : reservations) {
            byStatus.merge(r.getStatus(), 1L, Long::sum);
            if (r.getStatus() == ReservationStatus.APPROVED || r.getStatus() == ReservationStatus.COMPLETED) {
                reservedMinutes += Duration.between(r.getStartTime(), r.getEndTime()).toMinutes();
            }
        }
        return new ResourceUtilizationResponse(resource.getId(), resource.getName(),
                reservations.size(), byStatus, reservedMinutes / 60.0);
    }

    // ==================== create ====================

    @Transactional
    public Resource createResource(User actor, ResourceRequest request) {
        requireManager(actor);
        Department department = requireDepartment(request.getDepartmentId());
        requireCanManage(actor, department.getId());
        // the Factory Method pattern builds the right subclass for the type
        Resource resource = ResourceFactory.create(request.getType(), request, department);
        return save(resource);
    }

    // ==================== update ====================

    @Transactional
    public Resource updateResource(User actor, Long resourceId, ResourceUpdateRequest request) {
        requireManager(actor);
        Resource resource = requireResource(resourceId);
        requireCanManage(actor, resource.getDepartment().getId());

        if (request.getDepartmentId() != null) {
            Department department = requireDepartment(request.getDepartmentId());
            requireCanManage(actor, department.getId()); // a lab admin cannot move a resource to another department
            resource.setDepartment(department);
        }
        applyCommonFields(resource, request);
        applyTypeFields(resource, request);
        return save(resource);
    }

    // ==================== delete / status ====================

    /**
     * A resource that was never reserved and has no maintenance is really deleted
     * Otherwise it is only set to INACTIVE, so its reservation history is kept
     */
    @Transactional
    public DeleteOutcome deleteResource(User actor, Long resourceId) {
        requireManager(actor);
        requireResource(resourceId); // 404 when it does not exist
        // lock the row: nobody can reserve it while we decide
        Resource resource = resourceRepository.findByIdForUpdate(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
        requireCanManage(actor, resource.getDepartment().getId());

        boolean hasHistory = reservationRepository.existsByResourceId(resourceId)
                || !maintenanceRepository.findByResourceIdOrderByStartTimeDesc(resourceId).isEmpty();
        if (hasHistory) {
            resource.setStatus(ResourceStatus.INACTIVE);
            save(resource);
            return DeleteOutcome.DEACTIVATED;
        }
        try {
            resourceRepository.delete(resource);
            resourceRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The resource is in use and cannot be deleted");
        }
        return DeleteOutcome.DELETED;
    }

    @Transactional
    public Resource changeStatus(User actor, Long resourceId, ResourceStatus status) {
        requireManager(actor);
        Resource resource = requireResource(resourceId);
        requireCanManage(actor, resource.getDepartment().getId());
        resource.setStatus(status);
        return save(resource);
    }

    // ==================== helpers ====================

    private void applyCommonFields(Resource r, ResourceUpdateRequest req) {
        if (req.getName() != null) {
            r.setName(requireText(req.getName(), "name"));
        }
        if (req.getLocation() != null) {
            r.setLocation(requireText(req.getLocation(), "location"));
        }
        if (req.getDescription() != null) {
            r.setDescription(req.getDescription());
        }
        if (req.getCapacity() != null) {
            r.setCapacity(req.getCapacity());
        }
        if (req.getImagePath() != null) {
            r.setImagePath(req.getImagePath());
        }
        if (req.getStudentAccessible() != null) {
            r.setStudentAccessible(req.getStudentAccessible());
        }
        if (req.getOpenTime() != null) {
            r.setOpenTime(req.getOpenTime());
        }
        if (req.getCloseTime() != null) {
            r.setCloseTime(req.getCloseTime());
        }
        LocalTime open = r.getOpenTime();
        LocalTime close = r.getCloseTime();
        if ((open == null) != (close == null)) {
            throw badRequest("openTime and closeTime must be set together");
        }
        if (open != null && !close.isAfter(open)) {
            throw badRequest("closeTime must be after openTime");
        }
    }

    private void applyTypeFields(Resource r, ResourceUpdateRequest req) {
        boolean labFields = any(req.getLabNumber(), req.getSupervisor(),
                req.getAvailableWorkstations(), req.getSupportedActivities());
        boolean workstationFields = any(req.getSpecifications(), req.getInstalledSoftware(),
                req.getOperatingSystem());
        boolean equipmentFields = any(req.getModel(), req.getSerialNumber(),
                req.getUsageInstructions(), req.getRequiredTraining());
        boolean roomFields = any(req.getRoomNumber(), req.getSeatingCapacity(), req.getFacilities());

        if (labFields && !(r instanceof Laboratory)
                || workstationFields && !(r instanceof ComputerWorkstation)
                || equipmentFields && !(r instanceof ScientificEquipment)
                || roomFields && !(r instanceof MeetingRoom)) {
            throw badRequest("Some of the fields do not apply to a resource of type " + r.getType());
        }

        if (r instanceof Laboratory lab) {
            if (req.getLabNumber() != null) {
                lab.setLabNumber(requireText(req.getLabNumber(), "labNumber"));
            }
            if (req.getSupervisor() != null) {
                lab.setSupervisor(requireText(req.getSupervisor(), "supervisor"));
            }
            if (req.getAvailableWorkstations() != null) {
                lab.setAvailableWorkstations(req.getAvailableWorkstations());
            }
            if (req.getSupportedActivities() != null) {
                lab.setSupportedActivities(req.getSupportedActivities());
            }
        } else if (r instanceof ComputerWorkstation ws) {
            if (req.getSpecifications() != null) {
                ws.setSpecifications(requireText(req.getSpecifications(), "specifications"));
            }
            if (req.getInstalledSoftware() != null) {
                ws.setInstalledSoftware(req.getInstalledSoftware());
            }
            if (req.getOperatingSystem() != null) {
                ws.setOperatingSystem(requireText(req.getOperatingSystem(), "operatingSystem"));
            }
        } else if (r instanceof ScientificEquipment eq) {
            if (req.getModel() != null) {
                eq.setModel(requireText(req.getModel(), "model"));
            }
            if (req.getSerialNumber() != null) {
                eq.setSerialNumber(requireText(req.getSerialNumber(), "serialNumber"));
            }
            if (req.getUsageInstructions() != null) {
                eq.setUsageInstructions(req.getUsageInstructions());
            }
            if (req.getRequiredTraining() != null) {
                eq.setRequiredTraining(req.getRequiredTraining());
            }
        } else if (r instanceof MeetingRoom room) {
            if (req.getRoomNumber() != null) {
                room.setRoomNumber(requireText(req.getRoomNumber(), "roomNumber"));
            }
            if (req.getSeatingCapacity() != null) {
                room.setSeatingCapacity(req.getSeatingCapacity());
            }
            if (req.getFacilities() != null) {
                room.setFacilities(req.getFacilities());
            }
        }
    }

    private static boolean any(Object... values) {
        for (Object v : values) {
            if (v != null) {
                return true;
            }
        }
        return false;
    }

    private String requireText(String value, String field) {
        if (value.isBlank()) {
            throw badRequest(field + " must not be blank");
        }
        return value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    /** Saves and flushes now, so a duplicate lab number / room number / serial number is reported as 409 */
    private Resource save(Resource resource) {
        try {
            return resourceRepository.saveAndFlush(resource);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A resource with the same lab number, room number or serial number already exists");
        }
    }

    private void requireManager(User actor) {
        if (actor == null || (actor.getRole() != Role.SYSTEM_ADMIN && actor.getRole() != Role.LAB_ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can manage resources");
        }
    }

    /** SYSTEM_ADMIN: any department. LAB_ADMIN: only his own department */
    private void requireCanManage(User actor, Long departmentId) {
        if (actor.getRole() == Role.SYSTEM_ADMIN) {
            return;
        }
        if (!actor.getDepartment().getId().equals(departmentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only manage resources of your own department");
        }
    }

    private Resource requireResource(Long resourceId) {
        return resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
    }

    private Department requireDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found with id: " + departmentId));
    }
}
