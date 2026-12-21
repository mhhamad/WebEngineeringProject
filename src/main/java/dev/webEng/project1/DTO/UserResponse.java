package dev.webEng.project1.DTO;

import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Long universityId,
        Role role,
        Long departmentId,
        boolean blocked) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getUniversityId(),
                user.getRole(),
                user.getDepartment().getId(),
                user.isBlocked());
    }
}
