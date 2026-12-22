package dev.webEng.project1.DTO;

import dev.webEng.project1.Models.enums.ResourceStatus;
import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/admin/resources/{id}/status */
public record ResourceStatusRequest(@NotNull ResourceStatus status) {
}
