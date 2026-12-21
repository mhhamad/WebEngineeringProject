package dev.webEng.project1.Services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ProfileUpdateRequest;
import dev.webEng.project1.DTO.UserUpdateRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    public User getUser(Long userId) {
        return requireUser(userId);
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }


    @Transactional
    public User updateCurrentUser(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        String email = normalizeEmail(request.email());

        ensureEmailAvailable(email, userId);

        user.setFullName(request.name().trim());
        user.setEmail(email);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long userId, UserUpdateRequest request) {//by admin
        User user = requireUser(userId);
        Department department = requireDepartment(request.departmentId());
        String email = normalizeEmail(request.email());
        
        ensureEmailAvailable(email, userId);
        ensureUniversityIdAvailable(request.universityId(), userId);

        user.setFullName(request.name().trim());
        user.setEmail(email);
        user.setUniversityId(request.universityId());
        user.setDepartment(department);
        user.setRole(request.role());
        return userRepository.save(user);
    }

    @Transactional
    public User blockUser(Long userId) {
        User user = requireUser(userId);
        user.setBlocked(true);
        return userRepository.save(user);
    }

    @Transactional
    public User unblockUser(Long userId) {
        User user = requireUser(userId);
        user.setBlocked(false);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = requireUser(userId);
        userRepository.delete(user);
    }

    //===== utilites =====
    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + userId));
    }

    private Department requireDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found with id: " + departmentId));
    }

    private void ensureEmailAvailable(String email, Long userId) {
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
    }

    private void ensureUniversityIdAvailable(Long universityId, Long userId) {
        if (userRepository.existsByUniversityIdAndIdNot(universityId, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "University id already exists");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
