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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.DTO.ApprovalHistoryResponse;
import dev.webEng.project1.DTO.LabAdminReservationResponse;
import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.MaintenanceResponse;
import dev.webEng.project1.DTO.ReservationReasonRequest;
import dev.webEng.project1.DTO.ReservationStatisticsResponse;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.validation.Valid;

/**
 * Reservation decisions and maintenance for laboratory administrators
 * (a system administrator can use them too). The checks are in ReservationAdminService.
 */
@RestController
@RequestMapping("/api/lab-admin")
public class LabAdminController {

    private final ReservationAdminService service;

    public LabAdminController(ReservationAdminService service) {
        this.service = service;
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<LabAdminReservationResponse>> getReservations(
            @AuthenticationPrincipal WebUserDetails principal,
            @RequestParam(required = false) ReservationStatus status) {
        List<LabAdminReservationResponse> reservations = service
                .getReservations(principal.getUser(), status)
                .stream()
                .map(LabAdminReservationResponse::from)
                .toList();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/statistics")
    public ResponseEntity<ReservationStatisticsResponse> getStatistics(
            @AuthenticationPrincipal WebUserDetails principal) {
        return ResponseEntity.ok(service.getStatistics(principal.getUser()));
    }

    @GetMapping("/reservations/{reservationId}/history")
    public ResponseEntity<List<ApprovalHistoryResponse>> getHistory(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId) {
        List<ApprovalHistoryResponse> history = service
                .getHistory(principal.getUser(), reservationId)
                .stream()
                .map(ApprovalHistoryResponse::from)
                .toList();
        return ResponseEntity.ok(history);
    }

    @PatchMapping("/reservations/{reservationId}/approve")
    public ResponseEntity<LabAdminReservationResponse> approve(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId) {
        return ResponseEntity.ok(LabAdminReservationResponse.from(
                service.approve(principal.getUser(), reservationId)));
    }

    @PatchMapping("/reservations/{reservationId}/reject")
    public ResponseEntity<LabAdminReservationResponse> reject(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId,
            @RequestBody ReservationReasonRequest request) {
        return ResponseEntity.ok(LabAdminReservationResponse.from(
                service.reject(principal.getUser(), reservationId, request.reason())));
    }

    @PatchMapping("/reservations/{reservationId}/cancel")
    public ResponseEntity<LabAdminReservationResponse> cancel(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId,
            @RequestBody(required = false) ReservationReasonRequest request) {
        String reason = request == null ? null : request.reason();
        return ResponseEntity.ok(LabAdminReservationResponse.from(
                service.cancel(principal.getUser(), reservationId, reason)));
    }

    @PatchMapping("/reservations/{reservationId}/complete")
    public ResponseEntity<LabAdminReservationResponse> complete(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long reservationId) {
        return ResponseEntity.ok(LabAdminReservationResponse.from(
                service.complete(principal.getUser(), reservationId)));
    }

    @PostMapping("/resources/{resourceId}/maintenance")
    public ResponseEntity<MaintenanceResponse> scheduleMaintenance(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceSchedule maintenance = service.scheduleMaintenance(principal.getUser(), resourceId, request);
        return ResponseEntity.created(URI.create(
                "/api/lab-admin/resources/" + resourceId + "/maintenance"))
                .body(MaintenanceResponse.from(maintenance));
    }

    @GetMapping("/resources/{resourceId}/maintenance")
    public ResponseEntity<List<MaintenanceResponse>> getMaintenance(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        List<MaintenanceResponse> list = service
                .getMaintenance(principal.getUser(), resourceId)
                .stream()
                .map(MaintenanceResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }
}
