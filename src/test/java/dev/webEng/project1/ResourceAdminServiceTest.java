package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ResourceCategoryService;

/**
 * Tests the admin side of the resources (service level) on the seeded H2 data
 * (see ResourceSearchServiceTest for the data). Each test is rolled back.
 * Seeded users: admin@test.local (SYSTEM_ADMIN), labadmin@test.local (LAB_ADMIN, Computer Science = department 1),
 * student@test.local (STUDENT).
 */
@SpringBootTest
@Transactional
class ResourceAdminServiceTest {

    @Autowired
    private ResourceAdminService service;
    @Autowired
    private ResourceCategoryService categoryService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResourceRepository resourceRepository;

    private User user(String email) {
        return userRepository.findFirstByEmailIgnoreCase(email).orElseThrow();
    }

    private ResourceRequest labRequest(String labNumber, Long departmentId) {
        ResourceRequest req = new ResourceRequest();
        req.setType(ResourceType.LABORATORY);
        req.setName("New Lab " + labNumber);
        req.setLocation("Building Z");
        req.setCapacity(10);
        req.setOpenTime(LocalTime.of(8, 0));
        req.setCloseTime(LocalTime.of(16, 0));
        req.setDepartmentId(departmentId);
        req.setLabNumber(labNumber);
        req.setSupervisor("Dr. New");
        req.setAvailableWorkstations(5);
        return req;
    }

    private HttpStatus statusOf(ResponseStatusException e) {
        return HttpStatus.valueOf(e.getStatusCode().value());
    }

    // ---------- who can do what ----------

    @Test
    void systemAdminSeesAllResources() {
        assertEquals(8, service.getResources(user("admin@test.local")).size());
    }

    @Test
    void labAdminSeesOnlyHisDepartment() {
        Set<String> names = service.getResources(user("labadmin@test.local"))
                .stream().map(Resource::getName).collect(Collectors.toSet());
        assertEquals(Set.of("Networks Lab", "Faculty Workstation", "Meeting Room Alpha"), names);
    }

    @Test
    void studentCannotManageResources() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.getResources(user("student@test.local")));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));
    }

    @Test
    void labAdminCannotTouchAnotherDepartment() {
        // department 3 = Physics, the lab admin belongs to Computer Science
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createResource(user("labadmin@test.local"), labRequest("Z-1", 3L)));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));

        // resource 2 = Physics Lab
        e = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(user("labadmin@test.local"), 2L, ResourceStatus.UNAVAILABLE));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));
    }

    // ---------- create ----------

    @Test
    void createLaboratoryThroughTheFactory() {
        Resource created = service.createResource(user("admin@test.local"), labRequest("Z-1", 3L));
        assertInstanceOf(Laboratory.class, created);
        assertEquals(ResourceType.LABORATORY, created.getType());
        assertEquals(ResourceStatus.AVAILABLE, created.getStatus());
        assertEquals("Z-1", ((Laboratory) created).getLabNumber());
    }

    @Test
    void duplicateLabNumberIsAConflict() {
        // A-101 already belongs to Networks Lab
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createResource(user("admin@test.local"), labRequest("A-101", 1L)));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    @Test
    void unknownDepartmentIsNotFound() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createResource(user("admin@test.local"), labRequest("Z-2", 999L)));
        assertEquals(HttpStatus.NOT_FOUND, statusOf(e));
    }

    // ---------- update ----------

    @Test
    void updateChangesCommonAndTypeFields() {
        ResourceRequest req = labRequest("A-102", 1L);
        req.setSupervisor("Dr. Updated");
        Resource updated = service.updateResource(user("admin@test.local"), 1L, req);

        assertEquals("New Lab A-102", updated.getName());
        assertEquals(10, updated.getCapacity());
        assertEquals("Dr. Updated", ((Laboratory) updated).getSupervisor());
        assertEquals(ResourceStatus.AVAILABLE, updated.getStatus()); // has its own form
    }

    @Test
    void fieldsOfTheTypeAreRequired() {
        ResourceRequest req = labRequest(" ", 1L);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createResource(user("admin@test.local"), req));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));

        // resource 3 is a workstation, whatever type the form says
        e = assertThrows(ResponseStatusException.class,
                () -> service.updateResource(user("admin@test.local"), 3L, labRequest("Z-3", 2L)));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test
    void closeTimeMustBeAfterOpenTime() {
        ResourceRequest req = labRequest("A-101", 1L);
        req.setCloseTime(LocalTime.of(7, 0)); // it opens at 08:00
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.updateResource(user("admin@test.local"), 1L, req));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test
    void aResourceCanHaveACategory() {
        Long categoryId = categoryService.createCategory("Research").getId();
        ResourceRequest req = labRequest("Z-4", 1L);
        req.setCategoryId(categoryId);
        Resource lab = service.createResource(user("admin@test.local"), req);
        assertEquals("Research", lab.getCategory().getName());

        req.setCategoryId(null); // "None" in the form
        assertNull(service.updateResource(user("admin@test.local"), lab.getId(), req).getCategory());
    }

    // ---------- delete and status ----------

    @Test
    void resourceWithReservationsIsOnlyDeactivated() {
        // resource 1 has a reservation in the seeded data
        assertFalse(service.deleteResource(user("admin@test.local"), 1L));
        Resource resource = resourceRepository.findById(1L).orElseThrow(); // still in the database
        assertEquals(ResourceStatus.INACTIVE, resource.getStatus());
    }

    @Test
    void resourceWithMaintenanceIsOnlyDeactivated() {
        // resource 5 has a maintenance window in the seeded data and no reservation
        assertFalse(service.deleteResource(user("admin@test.local"), 5L));
        assertEquals(ResourceStatus.INACTIVE, resourceRepository.findById(5L).orElseThrow().getStatus());
    }

    @Test
    void resourceWithoutHistoryIsReallyDeleted() {
        Resource created = service.createResource(user("admin@test.local"), labRequest("Z-9", 3L));
        Long id = created.getId();

        assertTrue(service.deleteResource(user("admin@test.local"), id));
        assertTrue(resourceRepository.findById(id).isEmpty());
    }

    @Test
    void deletingAnUnknownResourceIsNotFound() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.deleteResource(user("admin@test.local"), 9999L));
        assertEquals(HttpStatus.NOT_FOUND, statusOf(e));
    }

    @Test
    void statusCanBeChangedAndRestored() {
        User admin = user("admin@test.local");
        assertEquals(ResourceStatus.UNDER_MAINTENANCE,
                service.changeStatus(admin, 1L, ResourceStatus.UNDER_MAINTENANCE).getStatus());
        assertEquals(ResourceStatus.AVAILABLE,
                service.changeStatus(admin, 1L, ResourceStatus.AVAILABLE).getStatus());
    }
}
