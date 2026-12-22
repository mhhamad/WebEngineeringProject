package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Repositories.ApprovalHistoryRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ReservationService;

/**
 * Simultaneous requests. The threads start at the same moment and each service call
 * runs in its own database transaction (so this test is NOT @Transactional and really commits).
 * Resource 7 = Meeting Room Alpha (Computer Science), used by no other test; it is cleaned afterwards.
 */
@SpringBootTest
@ActiveProfiles("local")
class ReservationConcurrencyTest {

    private static final long RESOURCE_ID = 7L;
    private static final int THREADS = 5;

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ReservationAdminService adminService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private ApprovalHistoryRepository historyRepository;

    @AfterEach
    void cleanUp() {
        List<Reservation> mine = reservationRepository.findByResourceIdOrderByStartTimeDesc(RESOURCE_ID);
        for (Reservation r : mine) {
            historyRepository.deleteAll(historyRepository.findByReservationIdOrderByActedAtAsc(r.getId()));
        }
        reservationRepository.deleteAll(mine);
    }

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private LocalDateTime slot(int hour) {
        return LocalDateTime.now().plusDays(2).withHour(hour).withMinute(0).withSecond(0).withNano(0);
    }

    /** Runs all tasks at the same moment; a task's result is its value or the exception it threw. */
    private List<Object> runTogether(List<Callable<Object>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        CyclicBarrier startTogether = new CyclicBarrier(tasks.size());
        try {
            List<Future<Object>> futures = new ArrayList<>();
            for (Callable<Object> task : tasks) {
                futures.add(pool.submit(() -> {
                    startTogether.await();
                    try {
                        return task.call();
                    } catch (ResponseStatusException e) {
                        return e;
                    }
                }));
            }
            List<Object> results = new ArrayList<>();
            for (Future<Object> f : futures) {
                results.add(f.get(60, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void onlyOneOfManySimultaneousRequestsForTheSameSlotSucceeds() throws Exception {
        Long userId = user("faculty@test.local").getId();
        ReservationRequest request = new ReservationRequest(RESOURCE_ID, slot(9), slot(10), "Meeting");

        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> reservationService.createReservation(userId, request));
        }
        List<Object> results = runTogether(tasks);

        long created = results.stream().filter(r -> r instanceof Reservation).count();
        long conflicts = results.stream()
                .filter(r -> r instanceof ResponseStatusException e && e.getStatusCode().value() == HttpStatus.CONFLICT.value())
                .count();
        assertEquals(1, created, "exactly one request may win");
        assertEquals(THREADS - 1, conflicts, "all the others must get 409");

        // transaction integrity: the rejected requests left nothing behind
        assertEquals(1, reservationRepository.findByResourceIdOrderByStartTimeDesc(RESOURCE_ID).size());
    }

    @Test
    void overlappingRequestsDoNotBothSucceed() throws Exception {
        Long userId = user("faculty@test.local").getId();
        List<Callable<Object>> tasks = List.of(
                () -> reservationService.createReservation(userId,
                        new ReservationRequest(RESOURCE_ID, slot(9), slot(11), "A")),
                () -> reservationService.createReservation(userId,
                        new ReservationRequest(RESOURCE_ID, slot(10), slot(12), "B")));
        List<Object> results = runTogether(tasks);

        assertEquals(1, results.stream().filter(r -> r instanceof Reservation).count());
        assertEquals(1, reservationRepository.findByResourceIdOrderByStartTimeDesc(RESOURCE_ID).size());
    }

    @Test
    void aReservationIsApprovedOnlyOnceWhenTwoAdminsClickTogether() throws Exception {
        Reservation pending = reservationService.createReservation(user("faculty@test.local").getId(),
                new ReservationRequest(RESOURCE_ID, slot(9), slot(10), "Meeting"));
        User admin = user("admin@test.local");
        User labAdmin = user("labadmin@test.local");

        List<Callable<Object>> tasks = List.of(
                () -> adminService.approve(admin, pending.getId()),
                () -> adminService.approve(labAdmin, pending.getId()));
        List<Object> results = runTogether(tasks);

        assertEquals(1, results.stream().filter(r -> r instanceof Reservation).count(), "one approval wins");
        assertEquals(1, results.stream().filter(r -> r instanceof ResponseStatusException).count(), "the other is refused");

        long approvedRows = historyRepository.findByReservationIdOrderByActedAtAsc(pending.getId()).stream()
                .map(ApprovalHistory::getAction)
                .filter(a -> a == ReservationStatus.APPROVED)
                .count();
        assertEquals(1, approvedRows, "the history must show a single approval");
    }
}
