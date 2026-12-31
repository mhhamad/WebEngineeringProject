package dev.webEng.project1.DTO;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.enums.ReservationStatus;

/** One entry of the approval history: the status the reservation changed to, by whom, when and why */
public record ApprovalHistoryResponse(
        Long id,
        ReservationStatus action,
        Long actedById,
        String actedByName,
        String reason,
        LocalDateTime actedAt) {

    public static ApprovalHistoryResponse from(ApprovalHistory h) {
         return new ApprovalHistoryResponse(
                h.getId(),
                h.getAction(),
                h.getActedBy().getId(),
                h.getActedBy().getFullName(),
                h.getReason(),
                h.getActedAt());
    }
}
