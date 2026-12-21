package dev.webEng.project1.DTO;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.enums.ReservationStatus;

public record ReservationResponse(
        Long id,
        Long resourceId,
        String resourceName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String purpose,
        ReservationStatus status,
        String rejectionReason,
        LocalDateTime createdAt) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getResource().getId(),
                reservation.getResource().getName(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getPurpose(),
                reservation.getStatus(),
                reservation.getRejectionReason(),
                reservation.getCreatedAt());
    }
}
