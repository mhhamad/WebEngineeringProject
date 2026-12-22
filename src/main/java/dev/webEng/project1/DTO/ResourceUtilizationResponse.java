package dev.webEng.project1.DTO;

import java.util.Map;

import dev.webEng.project1.Models.enums.ReservationStatus;

/**
 * How much a resource is used
 * reservedHours = total length of its APPROVED and COMPLETED reservations
 */
public record ResourceUtilizationResponse(
        Long resourceId,
        String resourceName,
        long totalReservations,
        Map<ReservationStatus, Long> reservationsByStatus,
        double reservedHours) {
}
