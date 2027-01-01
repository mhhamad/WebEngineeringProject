package dev.webEng.project1.Services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** The errors that refuse a request. The message is shown to the user. */
public final class Errors {

    private Errors() {
    }

    public static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public static ResponseStatusException forbidden(String message) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, message);
    }

    public static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    public static ResponseStatusException notFound(String what, Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found with id: " + id);
    }

    /** The trimmed name of a faculty, department or category. */
    static String requireName(String name) {
        if (name.isBlank()) {
            throw badRequest("The name must not be blank");
        }
        return name.trim();
    }
}
