package dev.webEng.project1.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import dev.webEng.project1.Models.enums.Role;

public record SignUpRequest(
        @NotBlank String name,

        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Long Department_Id,
        @NotNull Long University_Id,
        @NotNull Role role

){}
