package dev.webEng.project1.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DepartmentRequest(
        @NotBlank String name,
        @NotNull Long facultyId
) {
}
