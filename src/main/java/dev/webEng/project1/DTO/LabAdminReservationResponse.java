package dev.webEng.project1.DTO;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.Role;

/** A reservation as an administrator sees it: it also says who asked for it */
public record LabAdminReservationResponse(
        Long id,
        Long resourceId,
        String resourceName,
        Long departmentId,
        Long userId,
        String userName,
        String userEmail,
        Role userRole,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String purpose,
        ReservationStatus status,
        String rejectionReason,
        LocalDateTime createdAt) {

    public static LabAdminReservationResponse from(Reservation r) {
        return new LabAdminReservationResponse(
                r.getId(),
                r.getResource().getId(),
                r.getResource().getName(),
                r.getResource().getDepartment().getId(),
                r.getUser().getId(),
                r.getUser().getFullName(),
                r.getUser().getEmail(),
                r.getUser().getRole(),
                r.getStartTime(),
                r.getEndTime(),
                r.getPurpose(),
                r.getStatus(),
                r.getRejectionReason(),
                r.getCreatedAt());
    }
}
