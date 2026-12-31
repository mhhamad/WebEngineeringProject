package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Role-based access control over real HTTP (the server starts on a random port):
 * login with the seeded users and call protected endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class SecurityAccessTest {

    @Value("${local.server.port}")
    private int port;

    /** A client with its own session cookie. */
    private HttpClient client() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    private HttpClient loggedIn(String email) throws Exception {
        HttpClient client = client();
        HttpRequest login = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/Auth/signin"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"email\":\"" + email + "\",\"password\":\"Passw0rd!\"}"))
                .build();
        HttpResponse<String> response = client.send(login, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "login failed for " + email);
        return client;
    }

    private int get(HttpClient client, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
    }

    @Test
    void anonymousUsersAreBlocked() throws Exception {
        int status = get(client(), "/api/admin/resources");
        assertTrue(status == 401 || status == 403, "anonymous got " + status);
        status = get(client(), "/api/resources/search");
        assertTrue(status == 401 || status == 403, "anonymous got " + status);
    }

    @Test
    void studentCanBrowseButNotAdminister() throws Exception {
        HttpClient student = loggedIn("student@test.local");
        assertEquals(200, get(student, "/api/resources/search"));
        assertEquals(200, get(student, "/api/reservations/mine"));
        assertEquals(403, get(student, "/api/admin/resources"));
        assertEquals(403, get(student, "/api/lab-admin/reservations"));
        assertEquals(403, get(student, "/api/users"));
    }

    @Test
    void facultyMemberCannotAdminister() throws Exception {
        HttpClient faculty = loggedIn("faculty@test.local");
        assertEquals(200, get(faculty, "/api/resources/search"));
        assertEquals(403, get(faculty, "/api/admin/resources"));
        assertEquals(403, get(faculty, "/api/lab-admin/reservations"));
    }

    @Test
    void labAdminManagesResourcesAndReservationsButNotUsers() throws Exception {
        HttpClient labAdmin = loggedIn("labadmin@test.local");
        assertEquals(200, get(labAdmin, "/api/admin/resources"));
        assertEquals(200, get(labAdmin, "/api/lab-admin/reservations"));
        assertEquals(200, get(labAdmin, "/api/lab-admin/statistics"));
        assertEquals(403, get(labAdmin, "/api/users"));
        assertEquals(403, get(labAdmin, "/api/reservations/mine")); // reservations are for students and faculty
    }

    @Test
    void systemAdminCanDoEverything() throws Exception {
        HttpClient admin = loggedIn("admin@test.local");
        assertEquals(200, get(admin, "/api/admin/resources"));
        assertEquals(200, get(admin, "/api/lab-admin/reservations"));
        assertEquals(200, get(admin, "/api/users"));
    }
}
