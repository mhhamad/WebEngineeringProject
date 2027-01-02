package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.badRequest;
import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.notFound;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.PasswordChangeRequest;
import dev.webEng.project1.DTO.ProfileUpdateRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SystemSettingsService settingsService;
    private final PasswordEncoder passwordEncoder;

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    /** Users change their own name and email. */
    @Transactional
    public User updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, userId)) {
            throw conflict("Email already exists");
        }
        if (!email.equalsIgnoreCase(user.getEmail())) {
            settingsService.requireAllowedEmail(email);
        }
        user.setFullName(request.name().trim());
        user.setEmail(email);
        return user;
    }

    /** Users change their own password. They must know the current one, and type the new one twice. */
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = requireUser(userId);
        String newPassword = request.newPassword();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw badRequest("The current password is not correct");
        }
        if (!newPassword.equals(request.confirmPassword())) {
            throw badRequest("The new passwords do not match");
        }
        if (newPassword.equals(request.currentPassword())) {
            throw badRequest("The new password must be different from the current one");
        }
        // BCrypt accepts 72 bytes, and a letter that is not English can take more than one
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw badRequest("The new password is too long");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    // ===== system administrator: adminId is their own id, so they cannot lock themselves out =====

    @Transactional
    public User changeRole(Long adminId, Long userId, Role role) {
        User user = requireOtherUser(adminId, userId);
        user.setRole(role);
        return user;
    }

    @Transactional
    public User setBlocked(Long adminId, Long userId, boolean blocked) {
        User user = requireOtherUser(adminId, userId);
        user.setBlocked(blocked);
        return user;
    }

    @Transactional
    public void deleteUser(Long adminId, Long userId) {
        try {
            userRepository.delete(requireOtherUser(adminId, userId));
            userRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw conflict("This user has reservations or decisions and cannot be deleted. Block the account instead.");
        }
    }

    private User requireOtherUser(Long adminId, Long userId) {
        if (adminId.equals(userId)) {
            throw conflict("You cannot do this to your own account");
        }
        return requireUser(userId);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> notFound("User", userId));
    }
}
