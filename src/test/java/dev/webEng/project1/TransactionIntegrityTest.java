package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Repositories.ApprovalHistoryRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ReservationService;

/**
 * A reservation and its approval history are saved together or not at all.
 * The history repository is replaced by one that fails, and the first write must be undone.
 * The test is NOT @Transactional, so it sees what was really committed.
 */
@SpringBootTest
class TransactionIntegrityTest {

    private static final long RESOURCE_ID = 1L;

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ReservationAdminService adminService;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private UserRepository userRepository;
    @MockitoBean
    private ApprovalHistoryRepository historyRepository;

    private User user(String email) {
        return userRepository.findFirstByEmailIgnoreCase(email).orElseThrow();
    }

    private Reservation reserve(int hour) {
        LocalDateTime start = LocalDateTime.now().plusDays(3).withHour(hour).withMinute(0).withSecond(0).withNano(0);
        return reservationService.createReservation(user("student@test.local"),
                new ReservationRequest(RESOURCE_ID, start, start.plusHours(1), "Study"));
    }

    @Test
    void aReservationIsNotSavedWithoutItsHistory() {
        long before = reservationRepository.count();
        when(historyRepository.save(any())).thenThrow(new IllegalStateException("database problem"));

        assertThrows(IllegalStateException.class, () -> reserve(9));
        assertEquals(before, reservationRepository.count());
    }

    @Test
    void anApprovalIsUndoneWithoutItsHistory() {
        Reservation reservation = reserve(11);
        when(historyRepository.save(any())).thenThrow(new IllegalStateException("database problem"));

        assertThrows(IllegalStateException.class,
                () -> adminService.approve(user("labadmin@test.local"), reservation.getId()));
        assertEquals(ReservationStatus.PENDING_APPROVAL,
                reservationRepository.findById(reservation.getId()).orElseThrow().getStatus());
    }
}
