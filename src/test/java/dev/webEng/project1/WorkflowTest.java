package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Comparator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.UserRepository;

/**
 * The reservation workflow of the assignment, from registration to blocking the user,
 * done through the web pages like a real user. Resource 1 = Networks Lab (Computer Science).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WorkflowTest {

    private static final LocalDate DAY = LocalDate.now().plusDays(10);

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReservationRepository reservationRepository;

    private String reserve(Browser browser, String start, String end) throws Exception {
        return browser.submit("/reservations", "resourceId", "1", "date", DAY.toString(),
                "startTime", start, "endTime", end, "purpose", "Study");
    }

    private long latestReservationOf(User user) {
        return reservationRepository.findByUserIdOrderByStartTimeDesc(user.getId()).stream()
                .map(Reservation::getId).max(Comparator.naturalOrder()).orElseThrow();
    }

    @Test
    void theWholeReservationWorkflow() throws Exception {
        // 1. register with capital letters in the email, sign out, sign in
        Browser student = new Browser(port);
        HttpResponse<String> signUp = student.post("/signup", "name", "Workflow Student", "email", "Work.Flow@Test.Local",
                "password", Browser.PASSWORD, "departmentId", "1", "universityId", "770001", "role", "STUDENT");
        assertEquals(302, signUp.statusCode(), signUp.body());
        assertTrue(student.get("/home").body().contains("Workflow Student"));
        student.post("/logout");
        assertEquals(302, student.get("/reservations").statusCode());
        assertEquals(302, student.signIn("work.flow@test.local").statusCode());
        User user = userRepository.findFirstByEmailIgnoreCase("work.flow@test.local").orElseThrow();

        // 2. search, open the resource, reserve it
        assertTrue(student.get("/resources?name=networks&type=LABORATORY&minCapacity=20").body().contains("Networks Lab"));
        String page = reserve(student, "09:00", "10:00");
        assertTrue(page.contains("waiting for approval"), page);
        assertTrue(page.contains("Pending approval"), page);
        long first = latestReservationOf(user);
        assertTrue(student.get("/resources/1").body().contains(DAY + " 09:00"), "the slot is shown as taken");

        // 3. an overlapping reservation, and one during maintenance, are refused
        Browser faculty = Browser.signedIn(port, "faculty@test.local");
        assertTrue(reserve(faculty, "09:30", "10:30").contains("overlaps another reservation"));

        Browser labAdmin = Browser.signedIn(port, "labadmin@test.local");
        page = labAdmin.submit("/admin/resources/1/maintenance", "startTime", DAY + "T14:00",
                "endTime", DAY + "T15:00", "reason", "Cable check");
        assertTrue(page.contains("Maintenance scheduled.") && page.contains("Cable check"), page);
        assertTrue(reserve(student, "14:30", "15:30").contains("under scheduled maintenance"));

        // 4. the lab admin approves one request and rejects another; the student sees both
        page = labAdmin.submit("/admin/reservations/" + first + "/approve");
        assertTrue(page.contains("Reservation approved.") && page.contains("Workflow Student"), page);

        reserve(student, "11:00", "12:00");
        long second = latestReservationOf(user);
        assertTrue(labAdmin.submit("/admin/reservations/" + second + "/reject", "reason", " ")
                .contains("A rejection reason is required"));
        labAdmin.submit("/admin/reservations/" + second + "/reject", "reason", "Lab is used for an exam");
        page = student.get("/reservations").body();
        assertTrue(page.contains("Approved"), page);
        assertTrue(page.contains("Lab is used for an exam"), page);

        // 5. another user cannot cancel it; after the student cancels, the same slot is free again
        assertTrue(faculty.submit("/reservations/" + first + "/cancel").contains("Reservation not found"));
        assertTrue(student.submit("/reservations/" + first + "/cancel").contains("Reservation cancelled."));
        assertTrue(reserve(student, "09:00", "10:00").contains("waiting for approval"));

        // 6. the system admin blocks the student: the open session stops working at once
        Browser admin = Browser.signedIn(port, "admin@test.local");
        assertEquals(200, student.get("/home").statusCode());
        assertTrue(admin.submit("/admin/users/" + user.getId() + "/block").contains("User blocked."));
        assertEquals(302, student.get("/home").statusCode());
        HttpResponse<String> refused = student.signIn("work.flow@test.local");
        assertTrue(refused.body().contains("This account is blocked"));

        assertTrue(admin.submit("/admin/users/" + user.getId() + "/unblock").contains("User unblocked."));
        assertEquals(302, student.signIn("work.flow@test.local").statusCode());

        // a user with reservations is kept, because the history needs them
        assertTrue(admin.submit("/admin/users/" + user.getId() + "/delete").contains("Block the account instead"));
        assertFalse(userRepository.findById(user.getId()).isEmpty());
    }
}
