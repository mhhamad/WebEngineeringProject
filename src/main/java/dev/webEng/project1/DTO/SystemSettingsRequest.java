package dev.webEng.project1.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A blank allowedEmailDomain means that any email can register. */
public record SystemSettingsRequest(
        boolean registrationOpen,
        String allowedEmailDomain,
        @NotNull @Min(1) @Max(24) Integer maxReservationHours) {
}
