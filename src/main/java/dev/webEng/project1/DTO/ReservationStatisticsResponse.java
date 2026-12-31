package dev.webEng.project1.DTO;

import java.util.Map;

import dev.webEng.project1.Models.enums.ReservationStatus;

/** Number of reservations an administrator manages, in total and per status */
public record ReservationStatisticsResponse(
        long totalReservations,
        Map<ReservationStatus, Long> reservationsByStatus) {
}
