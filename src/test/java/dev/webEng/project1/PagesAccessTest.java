package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Repositories.ResourceCategoryRepository;
import dev.webEng.project1.Repositories.ResourceRepository;

/**
 * Opens every JSP page over real HTTP, as each role and signed out,
 * and checks the forms of the resource page.
 * Seeded data: resource 1 and reservation 1 belong to Computer Science, resource 4 is for faculty members only.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PagesAccessTest {

    private static final List<String> EVERY_USER = List.of("/home", "/resources", "/resources/1", "/profile");
    private static final List<String> STUDENT_AND_FACULTY = List.of("/reservations");
    private static final List<String> BOTH_ADMINS = List.of("/admin/resources", "/admin/resources/1",
            "/admin/reservations", "/admin/reservations?status=APPROVED", "/admin/reservations/1");
    private static final List<String> SYSTEM_ADMIN = List.of("/admin/users", "/admin/categories", "/admin/settings",
            "/admin/reference/faculties", "/admin/reference/departments");

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private ResourceCategoryRepository categoryRepository;

    private void assertPages(Browser browser, int expected, List<String> pages) throws Exception {
        for (String page : pages) {
            HttpResponse<String> response = browser.get(page);
            assertEquals(expected, response.statusCode(), page);
            // a JSP that fails halfway never writes its end
            assertTrue(response.body().contains("</html>"), page + " is not complete");
        }
    }

    // ---------- access ----------

    @Test
    void signedOutVisitorsAreSentToTheLoginPage() throws Exception {
        Browser visitor = new Browser(port);
        assertPages(visitor, 200, List.of("/login", "/signup"));
        assertEquals(200, visitor.get("/css/app.css").statusCode());

        for (List<String> pages : List.of(EVERY_USER, STUDENT_AND_FACULTY, BOTH_ADMINS, SYSTEM_ADMIN)) {
            for (String page : pages) {
                HttpResponse<String> response = visitor.get(page);
                assertEquals(302, response.statusCode(), page);
                assertTrue(Browser.location(response).endsWith("/login"), page);
            }
        }
        // nothing can be changed without signing in either
        assertTrue(Browser.location(visitor.post("/admin/reference/faculties", "name", "Hacked")).endsWith("/login"));
    }

    @Test
    void studentAndFacultyMemberPages() throws Exception {
        for (String email : List.of("student@test.local", "faculty@test.local")) {
            Browser user = Browser.signedIn(port, email);
            assertPages(user, 200, EVERY_USER);
            assertPages(user, 200, STUDENT_AND_FACULTY);
            assertPages(user, 403, BOTH_ADMINS);
            assertPages(user, 403, SYSTEM_ADMIN);
        }
    }

    @Test
    void labAdminPages() throws Exception {
        Browser labAdmin = Browser.signedIn(port, "labadmin@test.local");
        assertPages(labAdmin, 200, EVERY_USER);
        assertPages(labAdmin, 200, BOTH_ADMINS);
        assertPages(labAdmin, 403, STUDENT_AND_FACULTY);
        assertPages(labAdmin, 403, SYSTEM_ADMIN);
        assertPages(labAdmin, 403, List.of("/admin/resources/3")); // another department
    }

    @Test
    void systemAdminPages() throws Exception {
        Browser admin = Browser.signedIn(port, "admin@test.local");
        assertPages(admin, 200, EVERY_USER);
        assertPages(admin, 200, BOTH_ADMINS);
        assertPages(admin, 200, SYSTEM_ADMIN);
        assertPages(admin, 403, STUDENT_AND_FACULTY);
    }

    @Test
    void aStudentCannotOpenAResourceForFacultyMembers() throws Exception {
        assertPages(Browser.signedIn(port, "student@test.local"), 404, List.of("/resources/4", "/no-such-page"));
        assertPages(Browser.signedIn(port, "faculty@test.local"), 200, List.of("/resources/4"));
    }

    @Test
    void signInIgnoresCapitalLettersAndRefusesAWrongPassword() throws Exception {
        assertPages(Browser.signedIn(port, "Student@Test.Local"), 200, List.of("/home"));

        Browser visitor = new Browser(port);
        String page = visitor.post("/login", "email", "student@test.local", "password", "wrong").body();
        assertTrue(page.contains("Invalid email or password"));
        assertTrue(page.contains("value=\"student@test.local\"")); // the email does not have to be typed again
        assertEquals(302, visitor.get("/home").statusCode());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        Browser student = Browser.signedIn(port, "student@test.local");
        assertEquals(200, student.get("/home").statusCode());
        assertEquals(302, student.post("/logout").statusCode());
        assertEquals(302, student.get("/home").statusCode());
    }

    // ---------- search page ----------

    @Test
    void searchPageCombinesFiltersAndExplainsBadDates() throws Exception {
        Browser student = Browser.signedIn(port, "student@test.local");
        String page = student.get("/resources?name=lab&type=LABORATORY&minCapacity=25&location=&facultyId=&start=&end=").body();
        assertTrue(page.contains("Networks Lab"));
        assertFalse(page.contains("Physics Lab"));

        // seeded reservation of the Networks Lab: 25 Dec 2026, 10:00 to 12:00
        page = student.get("/resources?start=2026-12-25T10:30&end=2026-12-25T11:30").body();
        assertFalse(page.contains("Networks Lab"));
        assertTrue(page.contains("Meeting Room Alpha"));

        assertTrue(student.get("/resources?start=2026-12-25T10:30").body().contains("start and end must both be given"));
        assertTrue(student.get("/resources?minCapacity=abc").body().contains("Some filters are not valid"));
    }

    // ---------- resource form ----------

    @Test
    void untickedStudentAccessIsSaved() throws Exception {
        Browser labAdmin = Browser.signedIn(port, "labadmin@test.local");
        String page = labAdmin.submit("/admin/resources", "type", "MEETING_ROOM", "name", "Staff Room",
                "departmentId", "1", "location", "Building D", "capacity", "5",
                "roomNumber", "D-1", "seatingCapacity", "5"); // no studentAccessible, like an unticked checkbox
        assertTrue(page.contains("Resource created."), page);

        Resource room = resourceRepository.findAll().stream()
                .filter(r -> r.getName().equals("Staff Room")).findFirst().orElseThrow();
        assertFalse(room.isStudentAccessible());

        labAdmin.submit("/admin/resources/" + room.getId() + "/update", "name", "Staff Room",
                "departmentId", "1", "location", "Building D", "capacity", "6", "studentAccessible", "true",
                "roomNumber", "D-2", "seatingCapacity", "6");
        Resource updated = resourceRepository.findById(room.getId()).orElseThrow();
        assertTrue(updated.isStudentAccessible());
        assertEquals(6, updated.getCapacity());

        assertTrue(labAdmin.submit("/admin/resources/" + room.getId() + "/delete").contains("Resource deleted."));
    }

    @Test
    void formsAreValidatedAndErrorsAreReadable() throws Exception {
        Browser labAdmin = Browser.signedIn(port, "labadmin@test.local");
        String page = labAdmin.submit("/admin/resources", "type", "LABORATORY", "name", "Bad Lab",
                "departmentId", "1", "location", "Building D", "capacity", "5", "labNumber", "");
        assertTrue(page.contains("labNumber is required"), page);
        assertFalse(page.contains("BAD_REQUEST"));

        // department 2 is not the department of this lab admin
        page = labAdmin.submit("/admin/resources", "type", "MEETING_ROOM", "name", "Other Room",
                "departmentId", "2", "location", "X", "capacity", "5", "roomNumber", "X-1", "seatingCapacity", "5");
        assertTrue(page.contains("You can only manage resources of your own department"), page);
    }

    @Test
    void imagesOverFiveMegabytesGetANormalErrorPage() throws Exception {
        Browser labAdmin = Browser.signedIn(port, "labadmin@test.local");
        HttpResponse<String> response = labAdmin.upload("/admin/resources/1/image", "file", "image/png",
                new byte[7 * 1024 * 1024]);
        assertEquals(413, response.statusCode());
        assertTrue(response.body().contains("The image must not be larger than 5MB"));
    }

    // ---------- profile ----------

    @Test
    void usersChangeTheirPasswordOnTheProfilePage() throws Exception {
        // a user of their own, so the other tests can still sign in
        String email = "password.change@test.local";
        Browser user = new Browser(port);
        assertEquals(302, user.post("/signup", "name", "Password Change", "email", email, "password", Browser.PASSWORD,
                "departmentId", "1", "universityId", "770002", "role", "STUDENT").statusCode());

        String page = user.submit("/profile/password", "currentPassword", "wrong",
                "newPassword", "New-Passw0rd", "confirmPassword", "New-Passw0rd");
        assertTrue(page.contains("The current password is not correct"), page);
        page = user.submit("/profile/password", "currentPassword", Browser.PASSWORD,
                "newPassword", "New-Passw0rd", "confirmPassword", "Other-Passw0rd");
        assertTrue(page.contains("The new passwords do not match"), page);
        page = user.submit("/profile/password", "currentPassword", Browser.PASSWORD,
                "newPassword", "short", "confirmPassword", "short");
        assertTrue(page.contains("newPassword size must be between 8 and 72"), page);
        page = user.submit("/profile/password"); // no fields at all
        assertTrue(page.contains("currentPassword must not be blank"), page);
        assertEquals(302, Browser.signedIn(port, email).post("/logout").statusCode()); // still the old password

        page = user.submit("/profile/password", "currentPassword", Browser.PASSWORD,
                "newPassword", "New-Passw0rd", "confirmPassword", "New-Passw0rd");
        assertTrue(page.contains("Password changed."), page);
        assertFalse(page.contains("New-Passw0rd"), "a password is never written in the page");
        assertEquals(200, user.get("/home").statusCode()); // stays signed in

        // from now on only the new password works
        assertTrue(new Browser(port).signIn(email).body().contains("Invalid email or password"));
        HttpResponse<String> signIn = new Browser(port).post("/login", "email", email, "password", "New-Passw0rd");
        assertEquals(302, signIn.statusCode());
        assertTrue(Browser.location(signIn).endsWith("/home"));
    }

    @Test
    void aSignedOutVisitorCannotChangeAPassword() throws Exception {
        HttpResponse<String> response = new Browser(port).post("/profile/password", "currentPassword", Browser.PASSWORD,
                "newPassword", "New-Passw0rd", "confirmPassword", "New-Passw0rd");
        assertEquals(302, response.statusCode());
        assertTrue(Browser.location(response).endsWith("/login"));
    }

    // ---------- administration forms ----------

    @Test
    void referenceDataInUseCannotBeDeleted() throws Exception {
        Browser admin = Browser.signedIn(port, "admin@test.local");
        assertTrue(admin.submit("/admin/reference/faculties/1/delete").contains("This faculty has departments"));
        assertTrue(admin.submit("/admin/reference/departments/1/delete").contains("This department has users or resources"));

        admin.submit("/admin/categories", "name", "Teaching");
        Long category = categoryRepository.findAllByOrderByNameAsc().stream()
                .filter(c -> c.getName().equals("Teaching")).findFirst().orElseThrow().getId();
        admin.submit("/admin/resources", "type", "MEETING_ROOM", "name", "Teaching Room", "categoryId", category.toString(),
                "departmentId", "1", "location", "X", "capacity", "5", "roomNumber", "T-1", "seatingCapacity", "5");
        assertTrue(admin.submit("/admin/categories/" + category + "/delete").contains("This category is used by resources"));
    }

    @Test
    void categoriesAreUniqueAndEscaped() throws Exception {
        Browser admin = Browser.signedIn(port, "admin@test.local");
        assertTrue(admin.submit("/admin/categories", "name", "Research <b>")
                .contains("Research &lt;b&gt;")); // user text is always escaped
        assertTrue(admin.submit("/admin/categories", "name", "research <b>").contains("Category already exists"));
    }
}
