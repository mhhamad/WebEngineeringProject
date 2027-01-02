package dev.webEng.project1.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.SignUpRequest;
import dev.webEng.project1.Services.AuthService;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import dev.webEng.project1.Services.SystemSettingsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/** Sign-up, the sign-in page and the dashboard. Spring Security handles POST /login and /logout (see SecurityConfig). */
@Controller
@RequiredArgsConstructor // make construcor for final and and @notnull fields  
public class AuthController {

    private final AuthService authService;
    private final FacultyAndDepartmentService facultyService;
    private final SystemSettingsService settingsService;
    private final FormHelper forms;

    @GetMapping("/")
    public String index() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signUpPage(Model model) {
        model.addAttribute("registrationOpen", settingsService.getSettings().isRegistrationOpen());
        model.addAttribute("faculties", facultyService.getFaculties());
        model.addAttribute("departments", facultyService.getDepartments());
        return "signup";
    }

    /** A new user is signed in at once. A refused form is shown again with the reason. */
    @PostMapping("/signup")
    public String signUp(@ModelAttribute SignUpRequest form, HttpServletRequest request, Model model)
            throws ServletException {
        try {
            authService.register(forms.validate(form));// same job as @valid annotation
        } catch (ResponseStatusException refused) {
            model.addAttribute("error", refused.getReason());
            return signUpPage(model);
        }
        request.logout(); // starts a new session
        request.login(form.email().trim(), form.password());
        return "redirect:/home";
    }
}
