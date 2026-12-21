package dev.webEng.project1.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SignUpRequest(
        @NotBlank String name,

        @NotBlank @Email String email,
        @NotBlank String password,
        @NotNull Long Department_Id,
        @NotNull Long University_Id

){}
