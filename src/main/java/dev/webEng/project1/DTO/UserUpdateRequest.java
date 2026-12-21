package dev.webEng.project1.DTO;

import dev.webEng.project1.Models.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserUpdateRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull Long universityId,
        @NotNull Long departmentId,
        @NotNull Role role) {
}
