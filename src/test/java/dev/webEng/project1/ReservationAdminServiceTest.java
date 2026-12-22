package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.DTO.ReservationStatisticsResponse;
import dev.webEng.project1.DTO.ResourceUtilizationResponse;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ReservationService;

/**
 * Approval workflow and maintenance on the seeded H2 data. Dates are relative to "now". Each test is rolled back.
 * Resource 1 = Networks Lab (Computer Science, the department of labadmin@test.local).
 * Resource 3 = Dev Workstation 1 (Software Engineering: labadmin must NOT manage it).
 */
@SpringBootTest
@ActiveProfiles("local")
@Transactional
class ReservationAdminServiceTest {

    private static final long CS_RESOURCE = 1L;
    private static final long SE_RESOURCE = 3L;

    @Autowired
    private ReservationAdminService adminService;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ResourceAdminService resourceAdminService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private MaintenanceScheduleRepository maintenanceRepository;

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private LocalDateTime tomorrowAt(int hour) {
        return LocalDateTime.now().plusDays(1).withHour(hour).withMinute(0).withSecond(0).withNano(0);
    }

    /** A pending reservation of the student, tomorrow from startHour to startHour + 2. */
    private Reservation pending(long resourceId, int startHour) {
        return reservationService.createReservation(user("student@test.local").getId(),
                new ReservationRequest(resourceId, tomorrowAt(startHour), tomorrowAt(startHour + 2), "Study"));
    }

    private HttpStatus statusOf(ResponseStatusException e) {
        return HttpStatus.valueOf(e.getStatusCode().value());
    }

    // ---------- approve / reject ----------

    @Test
    void approveChangesStatusAndWritesHistory() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);

        Reservation approved = adminService.approve(labAdmin, r.getId());
        assertEquals(ReservationStatus.APPROVED, approved.getStatus());

        // the history has the request (by the student) and the decision (by the lab admin)
        List<ApprovalHistory> history = adminService.getHistory(labAdmin, r.getId()).stream()
                .sorted(java.util.Comparator.comparing(ApprovalHistory::getId)).toList();
        assertEquals(2, history.size());
        assertEquals(ReservationStatus.PENDING_APPROVAL, history.get(0).getAction());
        assertEquals(user("student@test.local").getId(), history.get(0).getActedBy().getId());
        assertEquals(ReservationStatus.APPROVED, history.get(1).getAction());
        assertEquals(labAdmin.getId(), history.get(1).getActedBy().getId());
    }

    @Test
    void rejectNeedsAReasonAndKeepsIt() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.reject(labAdmin, r.getId(), "  "));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));

        Reservation rejected = adminService.reject(labAdmin, r.getId(), "Lab is closed for an exam");
        assertEquals(ReservationStatus.REJECTED, rejected.getStatus());
        assertEquals("Lab is closed for an exam", rejected.getRejectionReason());
    }

    @Test
    void aDecisionCannotBeTakenTwice() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);
        adminService.approve(labAdmin, r.getId());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.approve(labAdmin, r.getId()));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    // ---------- who can do what ----------

    @Test
    void studentCannotDecide() {
        Reservation r = pending(CS_RESOURCE, 14);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.approve(user("student@test.local"), r.getId()));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));
    }

    @Test
    void labAdminCannotDecideOnAnotherDepartment() {
        Reservation r = pending(SE_RESOURCE, 14);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.approve(user("labadmin@test.local"), r.getId()));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));

        // the system administrator can
        assertEquals(ReservationStatus.APPROVED,
                adminService.approve(user("admin@test.local"), r.getId()).getStatus());
    }

    @Test
    void labAdminSeesOnlyReservationsOfHisDepartment() {
        Reservation other = pending(SE_RESOURCE, 14);
        Reservation mine = pending(CS_RESOURCE, 9);

        List<Reservation> labAdminList = adminService.getReservations(user("labadmin@test.local"), null);
        assertTrue(labAdminList.stream().allMatch(r -> r.getResource().getDepartment().getId().equals(1L)));
        assertTrue(labAdminList.stream().anyMatch(r -> r.getId().equals(mine.getId())));
        assertTrue(labAdminList.stream().noneMatch(r -> r.getId().equals(other.getId())));

        List<Reservation> adminList = adminService.getReservations(user("admin@test.local"), null);
        assertTrue(adminList.stream().anyMatch(r -> r.getId().equals(other.getId())));

        List<Reservation> onlyPending = adminService.getReservations(user("admin@test.local"),
                ReservationStatus.PENDING_APPROVAL);
        assertTrue(onlyPending.stream().allMatch(r -> r.getStatus() == ReservationStatus.PENDING_APPROVAL));
    }

    // ---------- cancel / complete ----------

    @Test
    void adminCanCancelAnApprovedReservationAndTheSlotIsFreed() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);
        adminService.approve(labAdmin, r.getId());

        Reservation cancelled = adminService.cancel(labAdmin, r.getId(), "Equipment failure");
        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
        assertEquals(3, adminService.getHistory(labAdmin, r.getId()).size()); // requested, approved, cancelled

        // the same slot can be requested again
        assertEquals(ReservationStatus.PENDING_APPROVAL, pending(CS_RESOURCE, 14).getStatus());
    }

    @Test
    void completeOnlyWorksAfterTheReservationStarted() {
        User labAdmin = user("labadmin@test.local");
        Reservation future = pending(CS_RESOURCE, 14);
        adminService.approve(labAdmin, future.getId());
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.complete(labAdmin, future.getId()));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));

        Reservation started = new Reservation();
        started.setUser(user("student@test.local"));
        started.setResource(resourceRepository.findById(CS_RESOURCE).orElseThrow());
        started.setStartTime(LocalDateTime.now().minusHours(2));
        started.setEndTime(LocalDateTime.now().plusHours(1));
        started.setPurpose("Running now");
        started.setStatus(ReservationStatus.APPROVED);
        reservationRepository.save(started);

        assertEquals(ReservationStatus.COMPLETED, adminService.complete(labAdmin, started.getId()).getStatus());
    }

    // ---------- maintenance ----------

    @Test
    void maintenanceBlocksNewReservationsAndApproval() {
        User labAdmin = user("labadmin@test.local");

        // a reservation is waiting; maintenance saved later (directly) must stop its approval
        Reservation waiting = pending(CS_RESOURCE, 14);
        MaintenanceSchedule m = new MaintenanceSchedule();
        m.setResource(resourceRepository.findById(CS_RESOURCE).orElseThrow());
        m.setStartTime(tomorrowAt(14));
        m.setEndTime(tomorrowAt(15));
        m.setReason("Late maintenance");
        maintenanceRepository.save(m);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.approve(labAdmin, waiting.getId()));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    @Test
    void scheduledMaintenanceStopsNewReservations() {
        User labAdmin = user("labadmin@test.local");
        adminService.scheduleMaintenance(labAdmin, CS_RESOURCE,
                new MaintenanceRequest(tomorrowAt(10), tomorrowAt(12), "Annual check"));

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> pending(CS_RESOURCE, 11));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
        assertEquals(1, adminService.getMaintenance(labAdmin, CS_RESOURCE).stream()
                .filter(x -> "Annual check".equals(x.getReason())).count());
    }

    @Test
    void maintenanceCannotOverlapReservationsOrOtherMaintenance() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);
        adminService.approve(labAdmin, r.getId());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.scheduleMaintenance(labAdmin, CS_RESOURCE,
                        new MaintenanceRequest(tomorrowAt(15), tomorrowAt(17), "Clash")));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));

        adminService.scheduleMaintenance(labAdmin, CS_RESOURCE,
                new MaintenanceRequest(tomorrowAt(18), tomorrowAt(20), "First"));
        e = assertThrows(ResponseStatusException.class,
                () -> adminService.scheduleMaintenance(labAdmin, CS_RESOURCE,
                        new MaintenanceRequest(tomorrowAt(19), tomorrowAt(21), "Second")));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    @Test
    void maintenanceInputIsValidatedAndScopedToTheDepartment() {
        User labAdmin = user("labadmin@test.local");
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> adminService.scheduleMaintenance(labAdmin, CS_RESOURCE,
                        new MaintenanceRequest(tomorrowAt(12), tomorrowAt(10), "Backwards")));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));

        e = assertThrows(ResponseStatusException.class,
                () -> adminService.scheduleMaintenance(labAdmin, SE_RESOURCE,
                        new MaintenanceRequest(tomorrowAt(10), tomorrowAt(12), "Other department")));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));
    }

    @Test
    void rejectedReservationKeepsNoApprovedSlot() {
        User labAdmin = user("labadmin@test.local");
        Reservation r = pending(CS_RESOURCE, 14);
        Reservation rejected = adminService.reject(labAdmin, r.getId(), "No");
        assertEquals(ReservationStatus.REJECTED, rejected.getStatus());
        // a rejected request frees the slot for someone else
        assertEquals(ReservationStatus.PENDING_APPROVAL, pending(CS_RESOURCE, 14).getStatus());
    }

    // ---------- history, utilization, statistics ----------

    @Test
    void utilizationCountsReservationsAndApprovedHours() {
        User admin = user("admin@test.local");
        ResourceUtilizationResponse before = resourceAdminService.getUtilization(admin, CS_RESOURCE);

        Reservation r = pending(CS_RESOURCE, 14); // 2 hours
        adminService.approve(admin, r.getId());
        ResourceUtilizationResponse after = resourceAdminService.getUtilization(admin, CS_RESOURCE);

        assertEquals(before.totalReservations() + 1, after.totalReservations());
        assertEquals(before.reservationsByStatus().get(ReservationStatus.APPROVED) + 1,
                after.reservationsByStatus().get(ReservationStatus.APPROVED));
        assertEquals(before.reservedHours() + 2.0, after.reservedHours(), 0.001);
    }

    @Test
    void resourceHistoryIsLimitedToManagers() {
        Reservation r = pending(CS_RESOURCE, 14);

        List<Reservation> history = resourceAdminService.getReservationHistory(user("labadmin@test.local"), CS_RESOURCE);
        assertTrue(history.stream().anyMatch(x -> x.getId().equals(r.getId())));
        assertTrue(history.stream().allMatch(x -> x.getResource().getId().equals(CS_RESOURCE)));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> resourceAdminService.getReservationHistory(user("labadmin@test.local"), SE_RESOURCE));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));

        e = assertThrows(ResponseStatusException.class,
                () -> resourceAdminService.getUtilization(user("student@test.local"), CS_RESOURCE));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));
    }

    @Test
    void statisticsCountOnlyWhatTheAdminManages() {
        User labAdmin = user("labadmin@test.local");
        User admin = user("admin@test.local");
        ReservationStatisticsResponse labBefore = adminService.getStatistics(labAdmin);
        ReservationStatisticsResponse adminBefore = adminService.getStatistics(admin);

        pending(SE_RESOURCE, 14); // another department

        assertEquals(labBefore.totalReservations(), adminService.getStatistics(labAdmin).totalReservations());
        assertEquals(adminBefore.totalReservations() + 1, adminService.getStatistics(admin).totalReservations());
        assertEquals(labBefore.totalReservations(), adminService.getReservations(labAdmin, null).size());
    }
}
