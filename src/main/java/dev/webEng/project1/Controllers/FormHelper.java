package dev.webEng.project1.Controllers;

import static dev.webEng.project1.Services.Errors.badRequest;

import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

/** What every form needs: validation, and the message shown after the redirect. */
@Component
@RequiredArgsConstructor
public class FormHelper {

    private static final Logger log = LoggerFactory.getLogger(FormHelper.class);

    private final Validator validator;

    /** Runs the action, then shows the success message or the reason why it was refused. */
    public boolean submit(RedirectAttributes redirect, String successMessage, Runnable action) {
        return submit(redirect, () -> {
            action.run();
            return successMessage;
        });
    }

    /** The same, for an action that chooses its own success message. */
    public boolean submit(RedirectAttributes redirect, Supplier<String> action) {
        try {
            redirect.addFlashAttribute("success", action.get());
            return true;
        } catch (ResponseStatusException refused) {
            redirect.addFlashAttribute("error", refused.getReason());
        } catch (RuntimeException unexpected) {
            log.error("Unexpected error in a form", unexpected);
            redirect.addFlashAttribute("error", "Something went wrong. Please try again.");
        }
        return false;
    }

    /** Checks the validation annotations of a form. */
    public <T> T validate(T form) {
        String problems = validator.validate(form).stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        if (!problems.isEmpty()) {
            throw badRequest(problems);
        }
        return form;
    }
}
