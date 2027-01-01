package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.badRequest;
import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.forbidden;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.SignUpRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;

/** Registration. Spring Security does the sign-in and sign-out (see SecurityConfig). */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final FacultyAndDepartmentService facultyService;
    private final PasswordEncoder passwordEncoder;
    private final SystemSettingsService settingsService;

    @Transactional
    public void register(SignUpRequest r) {
        if (!settingsService.getSettings().isRegistrationOpen()) {
            throw forbidden("Registration is closed");
        }
        if (r.role() != Role.STUDENT && r.role() != Role.FACULTY_MEMBER) {
            throw badRequest("Only students and faculty members can sign up");
        }

        String email = r.email().trim().toLowerCase();
        settingsService.requireAllowedEmail(email);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw conflict("Email already exists");
        }
        if (userRepository.existsByUniversityId(r.universityId())) {
            throw conflict("University id already exists");
        }

        User user = new User();
        user.setFullName(r.name().trim());
        user.setEmail(email);
        user.setUniversityId(r.universityId());
        user.setPasswordHash(passwordEncoder.encode(r.password()));
        user.setDepartment(facultyService.requireDepartment(r.departmentId()));
        user.setRole(r.role());
        userRepository.save(user);
    }
}
