package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.DTO.SystemSettingsRequest;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.ReservationService;
import dev.webEng.project1.Services.SystemSettingsService;

/**
 * Reservation rules on the seeded H2 data. All dates are relative to "now",
 * so the tests do not depend on the day they run. Each test is rolled back.
 * Resource 3 = Dev Workstation 1 (AVAILABLE, students allowed).
 */
@SpringBootTest
@Transactional
class ReservationServiceTest {

    private static final long WORKSTATION_ID = 3L;

    @Autowired
    private ReservationService service;
    @Autowired
    private SystemSettingsService settingsService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private MaintenanceScheduleRepository maintenanceRepository;

    private User student() {
        return userRepository.findFirstByEmailIgnoreCase("student@test.local").orElseThrow();
    }

    private LocalDateTime tomorrowAt(int hour) {
        return LocalDateTime.now().plusDays(1).withHour(hour).withMinute(0).withSecond(0).withNano(0);
    }

    private ReservationRequest request(LocalDateTime start, LocalDateTime end) {
        return new ReservationRequest(WORKSTATION_ID, start, end, "Study");
    }

    private HttpStatus statusOf(ResponseStatusException e) {
        return HttpStatus.valueOf(e.getStatusCode().value());
    }

    @Test
    void validReservationIsPendingApproval() {
        Reservation r = service.createReservation(student(), request(tomorrowAt(9), tomorrowAt(10)));
        assertEquals(ReservationStatus.PENDING_APPROVAL, r.getStatus());
    }

    @Test
    void reservationOutsideOperatingHoursIsRejected() {
        ResponseStatusException early = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(tomorrowAt(6), tomorrowAt(8))));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(early));
        ResponseStatusException late = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(tomorrowAt(16), tomorrowAt(18))));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(late));
        // exactly the opening hours are fine
        Reservation ok = service.createReservation(student(), request(tomorrowAt(8), tomorrowAt(17)));
        assertEquals(ReservationStatus.PENDING_APPROVAL, ok.getStatus());
    }

    @Test
    void reservationLongerThanTheSystemSettingIsRejected() {
        settingsService.updateSettings(new SystemSettingsRequest(true, null, 2));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(tomorrowAt(9), tomorrowAt(12))));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
        // exactly the limit is fine
        service.createReservation(student(), request(tomorrowAt(9), tomorrowAt(11)));
    }

    @Test
    void reservationOverSeveralDaysIsRejected() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(),
                        request(tomorrowAt(9), tomorrowAt(10).plusDays(1))));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test
    void reservationInThePastIsRejected() {
        LocalDateTime start = LocalDateTime.now().minusHours(3);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(start, start.plusHours(1))));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test
    void reservationDuringMaintenanceIsRejected() {
        MaintenanceSchedule m = new MaintenanceSchedule();
        m.setResource(resourceRepository.findById(WORKSTATION_ID).orElseThrow());
        m.setStartTime(tomorrowAt(10));
        m.setEndTime(tomorrowAt(12));
        m.setReason("Test maintenance");
        maintenanceRepository.save(m);

        // overlaps the maintenance window 10:00-12:00
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(tomorrowAt(11), tomorrowAt(13))));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));

        // right after the maintenance window it is fine
        Reservation ok = service.createReservation(student(), request(tomorrowAt(12), tomorrowAt(13)));
        assertEquals(ReservationStatus.PENDING_APPROVAL, ok.getStatus());
    }

    @Test
    void overlappingReservationIsRejected() {
        service.createReservation(student(), request(tomorrowAt(9), tomorrowAt(11)));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(student(), request(tomorrowAt(10), tomorrowAt(12))));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    @Test
    void futureReservationCanBeCancelledAndFreesTheSlot() {
        User user = student();
        Reservation r = service.createReservation(user, request(tomorrowAt(9), tomorrowAt(10)));
        Reservation cancelled = service.cancelMyReservation(user, r.getId());
        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());

        // the same slot can be booked again
        Reservation again = service.createReservation(user, request(tomorrowAt(9), tomorrowAt(10)));
        assertEquals(ReservationStatus.PENDING_APPROVAL, again.getStatus());
    }

    @Test
    void reservationThatAlreadyStartedCannotBeCancelled() {
        User user = student();
        Reservation started = new Reservation();
        started.setUser(user);
        started.setResource(resourceRepository.findById(WORKSTATION_ID).orElseThrow());
        started.setStartTime(LocalDateTime.now().minusHours(1));
        started.setEndTime(LocalDateTime.now().plusHours(1));
        started.setPurpose("Running now");
        started.setStatus(ReservationStatus.APPROVED);
        reservationRepository.save(started);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.cancelMyReservation(user, started.getId()));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }
}
