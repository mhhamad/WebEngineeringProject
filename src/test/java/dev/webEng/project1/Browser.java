package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/** A very small browser for the tests: it has its own session cookie, and sends forms to the running server. */
class Browser {

    static final String PASSWORD = "Passw0rd!";

    private final int port;
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

    Browser(int port) {
        this.port = port;
    }

    static Browser signedIn(int port, String email) throws Exception {
        Browser browser = new Browser(port);
        assertEquals(302, browser.signIn(email).statusCode(), "login failed for " + email);
        return browser;
    }

    HttpResponse<String> signIn(String email) throws Exception {
        return post("/login", "email", email, "password", PASSWORD);
    }

    /** Redirects are not followed, so a test can check them. */
    HttpResponse<String> get(String path) throws Exception {
        return send(request(path).GET());
    }

    /** Sends a form given as name, value, name, value, ... */
    HttpResponse<String> post(String path, String... fields) throws Exception {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < fields.length; i += 2) {
            body.append(i == 0 ? "" : "&").append(encode(fields[i])).append('=').append(encode(fields[i + 1]));
        }
        return send(request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())));
    }

    /** Sends a form, follows the redirect, and returns the HTML of the page that is shown. */
    String submit(String path, String... fields) throws Exception {
        return follow(post(path, fields));
    }

    String follow(HttpResponse<String> response) throws Exception {
        assertEquals(302, response.statusCode(), response.body());
        HttpResponse<String> page = get(URI.create(location(response)).getRawPath());
        assertEquals(200, page.statusCode());
        return page.body();
    }

    /** Sends one file as a multipart form. */
    HttpResponse<String> upload(String path, String field, String contentType, byte[] file) throws Exception {
        String boundary = "test-boundary";
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.writeBytes(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + field
                + "\"; filename=\"image\"\r\nContent-Type: " + contentType + "\r\n\r\n")
                .getBytes(StandardCharsets.UTF_8));
        body.writeBytes(file);
        body.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return send(request(path).header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())));
    }

    static String location(HttpResponse<String> response) {
        return response.headers().firstValue("Location").orElse("");
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).header("Accept", "text/html");
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
