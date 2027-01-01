package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Services.ResourceSearchService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;

/**
 * Tests the whole search (strategies + visibility rule) against the in-memory H2 database.
 * The data comes from TestDataSeeder:
 *  1 Networks Lab (lab, A, CS, 30, AVAILABLE, booked 25 Dec 10:00-12:00)
 *  2 Physics Lab (lab, B, Physics, 20, UNDER_MAINTENANCE)
 *  3 Dev Workstation 1 (workstation, A, SE, 1, AVAILABLE)
 *  4 Faculty Workstation (workstation, A, CS, 1, AVAILABLE, faculty only)
 *  5 Oscilloscope (equipment, B, Physics, 1, AVAILABLE, maintenance 25 Dec 13:00-15:00)
 *  6 Old Spectrometer (equipment, B, Physics, 1, INACTIVE)
 *  7 Meeting Room Alpha (room, C, CS, 12, AVAILABLE)
 *  8 Board Room (room, C, SE, 25, UNAVAILABLE, faculty only)
 */
@SpringBootTest
class ResourceSearchServiceTest {

    @Autowired
    private ResourceSearchService service;

    // ---------- helpers ----------

    private Set<String> names(List<Resource> resources) {
        return resources.stream().map(Resource::getName).collect(Collectors.toSet());
    }

    private Set<String> as(Role role, ResourceSearchCriteria criteria) {
        return names(service.search(criteria, role));
    }

    private LocalDateTime dec25(int hour, int minute) {
        return LocalDateTime.of(2026, 12, 25, hour, minute);
    }

    // ---------- visibility ----------

    @Test
    void studentSeesOnlyAllowedResources() {
        assertEquals(Set.of("Networks Lab", "Physics Lab", "Dev Workstation 1", "Oscilloscope", "Meeting Room Alpha"),
                as(Role.STUDENT, new ResourceSearchCriteria()));
    }

    @Test
    void facultyMemberSeesEverythingExceptInactive() {
        Set<String> result = as(Role.FACULTY_MEMBER, new ResourceSearchCriteria());
        assertEquals(7, result.size());
        assertTrue(!result.contains("Old Spectrometer"));
    }

    @Test
    void adminsSeeEverything() {
        assertEquals(8, as(Role.LAB_ADMIN, new ResourceSearchCriteria()).size());
        assertEquals(8, as(Role.SYSTEM_ADMIN, new ResourceSearchCriteria()).size());
    }

    // ---------- single strategies ----------

    @Test
    void nameIsCaseInsensitiveAndPartial() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setName("LAB");
        assertEquals(Set.of("Networks Lab", "Physics Lab"), as(Role.STUDENT, c));
    }

    @Test
    void filterByType() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setType(ResourceType.MEETING_ROOM);
        assertEquals(Set.of("Meeting Room Alpha", "Board Room"), as(Role.LAB_ADMIN, c));
    }

    @Test
    void filterByLocation() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setLocation("building c");
        assertEquals(Set.of("Meeting Room Alpha", "Board Room"), as(Role.LAB_ADMIN, c));
    }

    @Test
    void filterByMinCapacity() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setMinCapacity(20);
        assertEquals(Set.of("Networks Lab", "Physics Lab", "Board Room"), as(Role.LAB_ADMIN, c));
    }

    @Test
    void filterByStatus() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setStatus(ResourceStatus.UNDER_MAINTENANCE);
        assertEquals(Set.of("Physics Lab"), as(Role.STUDENT, c));
    }

    @Test
    void filterByFacultyAndDepartment() {
        ResourceSearchCriteria faculty = new ResourceSearchCriteria();
        faculty.setFacultyId(2L); // Science
        assertEquals(Set.of("Physics Lab", "Oscilloscope", "Old Spectrometer"), as(Role.LAB_ADMIN, faculty));

        ResourceSearchCriteria department = new ResourceSearchCriteria();
        department.setDepartmentId(1L); // Computer Science
        assertEquals(Set.of("Networks Lab", "Faculty Workstation", "Meeting Room Alpha"),
                as(Role.LAB_ADMIN, department));
    }

    @Test
    void filterBySpecifications() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setSpecifications("windows docker");
        assertEquals(Set.of("Dev Workstation 1"), as(Role.STUDENT, c));

        c.setSpecifications("xyz");
        assertTrue(as(Role.STUDENT, c).isEmpty());
    }

    @Test
    void specificationsAlsoSearchScientificEquipment() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setSpecifications("tektronix"); // model
        assertEquals(Set.of("Oscilloscope"), as(Role.STUDENT, c));

        c.setSpecifications("electronics calibrate"); // required training + usage instructions
        assertEquals(Set.of("Oscilloscope"), as(Role.STUDENT, c));

        c.setSpecifications("SN-1001"); // serial number
        assertEquals(Set.of("Oscilloscope"), as(Role.STUDENT, c));

        c.setSpecifications("sp-200"); // Old Spectrometer is INACTIVE: only admins see it
        assertTrue(as(Role.STUDENT, c).isEmpty());
        assertEquals(Set.of("Old Spectrometer"), as(Role.LAB_ADMIN, c));
    }

    @Test
    void specificationsWordsMustAllMatchTheSameResource() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setSpecifications("docker tektronix"); // one word per resource: no single resource has both
        assertTrue(as(Role.LAB_ADMIN, c).isEmpty());
    }

    @Test
    void startAndEndMustBeAValidPeriod() {
        ResourceSearchCriteria onlyStart = new ResourceSearchCriteria();
        onlyStart.setStart(dec25(10, 0));
        assertThrows(ResponseStatusException.class, () -> as(Role.STUDENT, onlyStart));

        ResourceSearchCriteria inverted = new ResourceSearchCriteria();
        inverted.setStart(dec25(11, 0));
        inverted.setEnd(dec25(10, 0));
        assertThrows(ResponseStatusException.class, () -> as(Role.STUDENT, inverted));
    }

    // ---------- combining criteria ----------

    @Test
    void severalCriteriaAreCombinedWithAnd() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setType(ResourceType.LABORATORY);
        c.setMinCapacity(25);
        assertEquals(Set.of("Networks Lab"), as(Role.STUDENT, c));
    }

    // ---------- date and time ----------

    @Test
    void bookedResourceIsNotFreeDuringItsReservation() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setStart(dec25(10, 30));
        c.setEnd(dec25(11, 30));
        Set<String> result = as(Role.STUDENT, c);
        assertTrue(!result.contains("Networks Lab"));
        assertEquals(Set.of("Dev Workstation 1", "Oscilloscope", "Meeting Room Alpha"), result);
    }

    @Test
    void windowStartingWhenReservationEndsIsNotAnOverlap() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setStart(dec25(12, 0));
        c.setEnd(dec25(13, 0));
        assertTrue(as(Role.STUDENT, c).contains("Networks Lab"));
        assertTrue(as(Role.STUDENT, c).contains("Oscilloscope")); // maintenance starts exactly at 13:00
    }

    @Test
    void resourceUnderMaintenanceIsNotFree() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setStart(dec25(13, 30));
        c.setEnd(dec25(14, 30));
        assertTrue(!as(Role.STUDENT, c).contains("Oscilloscope"));
    }

    @Test
    void nothingIsFreeOutsideOperatingHours() {
        ResourceSearchCriteria c = new ResourceSearchCriteria();
        c.setStart(dec25(16, 0));
        c.setEnd(dec25(18, 0));
        assertTrue(as(Role.STUDENT, c).isEmpty());
    }
}
