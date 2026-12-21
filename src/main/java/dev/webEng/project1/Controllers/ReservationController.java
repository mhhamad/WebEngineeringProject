package dev.webEng.project1.Controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.DTO.ReservationResponse;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Services.ReservationService;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @AuthenticationPrincipal WebUserDetails principal,
            @Valid @RequestBody ReservationRequest request) {
        Reservation reservation = reservationService.createReservation(
                principal.getUser().getId(), request);
        return ResponseEntity.created(
                URI.create("/api/reservations/" + reservation.getId()))
                .body(ReservationResponse.from(reservation));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
            @AuthenticationPrincipal WebUserDetails principal) {
        List<ReservationResponse> reservations = reservationService
                .getMyReservations(principal.getUser().getId())
                .stream()
                .map(ReservationResponse::from)
                .toList();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> getMyReservation(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId) {
        Reservation reservation = reservationService.getMyReservation(
                principal.getUser().getId(), reservationId);
        return ResponseEntity.ok(ReservationResponse.from(reservation));
    }

    @PatchMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancelMyReservation(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId) {
        Reservation reservation = reservationService.cancelMyReservation(
                principal.getUser().getId(), reservationId);
        return ResponseEntity.ok(ReservationResponse.from(reservation));
    }
}
