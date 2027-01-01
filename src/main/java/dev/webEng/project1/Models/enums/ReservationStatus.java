package dev.webEng.project1.Models.enums;

import java.util.List;

public enum ReservationStatus {
    PENDING_APPROVAL, APPROVED, REJECTED, CANCELLED, COMPLETED;

    /** The open statuses: these reservations take their time slot, and can still be cancelled. */
    public static final List<ReservationStatus> OPEN = List.of(PENDING_APPROVAL, APPROVED);
}
