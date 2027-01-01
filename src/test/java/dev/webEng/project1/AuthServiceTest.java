package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.SignUpRequest;
import dev.webEng.project1.DTO.SystemSettingsRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.AuthService;
import dev.webEng.project1.Services.SystemSettingsService;

/** Registration and its settings; PagesAccessTest signs in over HTTP. Each test is rolled back. */
@SpringBootTest
@Transactional
class AuthServiceTest {

    private static final String PASSWORD = "Passw0rd!";

    @Autowired
    private AuthService service;
    @Autowired
    private SystemSettingsService settingsService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private SignUpRequest signUp(String email, long universityId, Role role) {
        return new SignUpRequest("New User", email, PASSWORD, 1L, universityId, role);
    }

    private int statusOf(Runnable action) {
        return assertThrows(ResponseStatusException.class, action::run).getStatusCode().value();
    }

    @Test
    void registrationSavesALowercaseEmailAndAHashedPassword() {
        service.register(signUp(" New.User@Example.com ", 5001L, Role.STUDENT));

        User user = userRepository.findFirstByEmailIgnoreCase("new.user@example.com").orElseThrow();
        assertNotEquals(PASSWORD, user.getPasswordHash());
        assertTrue(passwordEncoder.matches(PASSWORD, user.getPasswordHash()));
        assertEquals(Role.STUDENT, user.getRole());
    }

    @Test
    void accountsSavedWithCapitalLettersCanSignIn() {
        User student = userRepository.findFirstByEmailIgnoreCase("student@test.local").orElseThrow();
        student.setEmail("Student@Test.Local"); // as older versions of the application saved it
        userRepository.saveAndFlush(student);

        assertTrue(userDetailsService.loadUserByUsername("student@test.local").isEnabled());
    }

    @Test
    void duplicatesAreRefused() {
        assertEquals(409, statusOf(() -> service.register(signUp("STUDENT@test.local", 5002L, Role.STUDENT))));
        assertEquals(409, statusOf(() -> service.register(signUp("other@example.com", 9003L, Role.STUDENT))));
    }

    @Test
    void nobodyCanRegisterAsAnAdministrator() {
        assertEquals(400, statusOf(() -> service.register(signUp("a@example.com", 5003L, Role.SYSTEM_ADMIN))));
        assertEquals(400, statusOf(() -> service.register(signUp("a@example.com", 5003L, Role.LAB_ADMIN))));
    }

    @Test
    void anUnknownDepartmentIsRefused() {
        assertEquals(404, statusOf(() -> service.register(
                new SignUpRequest("New User", "a@example.com", PASSWORD, 999L, 5004L, Role.STUDENT))));
    }

    @Test
    void registrationCanBeClosed() {
        settingsService.updateSettings(new SystemSettingsRequest(false, "", 24));
        assertEquals(403, statusOf(() -> service.register(signUp("a@example.com", 5005L, Role.STUDENT))));
    }

    @Test
    void theEmailDomainCanBeRestricted() {
        settingsService.updateSettings(new SystemSettingsRequest(true, "@Just.edu.jo", 24));
        service.register(signUp("a@just.edu.jo", 5006L, Role.STUDENT));
        service.register(signUp("b@cit.just.edu.jo", 5007L, Role.STUDENT));
        assertEquals(400, statusOf(() -> service.register(signUp("c@example.com", 5008L, Role.STUDENT))));
        assertEquals(400, statusOf(() -> service.register(signUp("d@notjust.edu.jo", 5009L, Role.STUDENT))));
        assertEquals(400, statusOf(() -> settingsService.updateSettings(
                new SystemSettingsRequest(true, "not a domain", 24))));
    }
}
