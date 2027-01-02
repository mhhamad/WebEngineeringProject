package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.PasswordChangeRequest;
import dev.webEng.project1.DTO.ProfileUpdateRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.UserService;

/** Profiles and user management. Each test is rolled back. */
@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService service;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user(String email) {
        return userRepository.findFirstByEmailIgnoreCase(email).orElseThrow();
    }

    private Long adminId() {
        return user("admin@test.local").getId();
    }

    private void assertConflict(Runnable action) {
        assertEquals(409, assertThrows(ResponseStatusException.class, action::run).getStatusCode().value());
    }

    @Test
    void usersUpdateTheirOwnProfile() {
        User student = service.updateProfile(user("student@test.local").getId(),
                new ProfileUpdateRequest(" New Name ", "New@Test.Local"));
        assertEquals("New Name", student.getFullName());
        assertEquals("new@test.local", student.getEmail());

        assertConflict(() -> service.updateProfile(student.getId(),
                new ProfileUpdateRequest("New Name", "ADMIN@test.local")));
    }

    private void assertPasswordRefused(String reason, String current, String newPassword, String confirm) {
        User student = user("student@test.local");
        String hash = student.getPasswordHash();
        ResponseStatusException refused = assertThrows(ResponseStatusException.class, () -> service.changePassword(
                student.getId(), new PasswordChangeRequest(current, newPassword, confirm)));
        assertEquals(400, refused.getStatusCode().value());
        assertEquals(reason, refused.getReason());
        assertEquals(hash, user("student@test.local").getPasswordHash(), "the password must not change");
    }

    @Test
    void usersChangeTheirOwnPassword() {
        String othersHash = user("faculty@test.local").getPasswordHash();
        service.changePassword(user("student@test.local").getId(),
                new PasswordChangeRequest(Browser.PASSWORD, "New-Passw0rd", "New-Passw0rd"));
        userRepository.flush();

        String hash = user("student@test.local").getPasswordHash();
        assertTrue(passwordEncoder.matches("New-Passw0rd", hash));
        assertFalse(passwordEncoder.matches(Browser.PASSWORD, hash));
        assertFalse(hash.contains("New-Passw0rd"), "only the hash is saved");
        assertEquals(othersHash, user("faculty@test.local").getPasswordHash());
    }

    @Test
    void aWrongPasswordChangeIsRefused() {
        assertPasswordRefused("The current password is not correct", "wrong", "New-Passw0rd", "New-Passw0rd");
        assertPasswordRefused("The new passwords do not match", Browser.PASSWORD, "New-Passw0rd", "new-passw0rd");
        assertPasswordRefused("The new password must be different from the current one",
                Browser.PASSWORD, Browser.PASSWORD, Browser.PASSWORD);
        String arabic = "\u0645".repeat(40); // 40 letters, but 80 bytes
        assertPasswordRefused("The new password is too long", Browser.PASSWORD, arabic, arabic);
    }

    @Test
    void theAdminBlocksUnblocksAndPromotesUsers() {
        Long studentId = user("student@test.local").getId();
        assertTrue(service.setBlocked(adminId(), studentId, true).isBlocked());
        assertFalse(service.setBlocked(adminId(), studentId, false).isBlocked());

        assertEquals(Role.LAB_ADMIN, service.changeRole(adminId(), studentId, Role.LAB_ADMIN).getRole());
    }

    @Test
    void theAdminCannotLockThemselvesOut() {
        Long id = adminId();
        assertConflict(() -> service.setBlocked(id, id, true));
        assertConflict(() -> service.deleteUser(id, id));
        assertConflict(() -> service.changeRole(id, id, Role.STUDENT));
    }

    @Test
    void aUserWithoutReservationsIsDeleted() {
        Long id = user("faculty@test.local").getId();
        service.deleteUser(adminId(), id);
        assertTrue(userRepository.findById(id).isEmpty());
    }

    @Test
    void aUserWithReservationsIsNotDeleted() {
        assertConflict(() -> service.deleteUser(adminId(), user("student@test.local").getId()));
    }
}
