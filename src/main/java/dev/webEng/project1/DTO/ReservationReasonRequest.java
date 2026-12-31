package dev.webEng.project1.DTO;

/** Body of reject / cancel, The reason is required for reject and optional for cancel */
public record ReservationReasonRequest(String reason) {
}
