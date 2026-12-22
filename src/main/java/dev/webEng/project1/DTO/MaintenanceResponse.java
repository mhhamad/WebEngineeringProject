package dev.webEng.project1.DTO;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.MaintenanceSchedule;

public record MaintenanceResponse(
        Long id,
        Long resourceId,
        String resourceName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String reason) {

    public static MaintenanceResponse from(MaintenanceSchedule m) {
        return new MaintenanceResponse(
                m.getId(),
                m.getResource().getId(),
                m.getResource().getName(),
                m.getStartTime(),
                m.getEndTime(),
                m.getReason());
    }
}
