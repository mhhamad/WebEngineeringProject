package dev.webEng.project1.Services;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.ApprovalHistoryRepository;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import dev.webEng.project1.Repositories.UserRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;
    private final ApprovalHistoryRepository approvalHistoryRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            ResourceRepository resourceRepository,
            UserRepository userRepository,
            MaintenanceScheduleRepository maintenanceRepository,
            ApprovalHistoryRepository approvalHistoryRepository) {
        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.approvalHistoryRepository = approvalHistoryRepository;
    }

    @Transactional
    public Reservation createReservation(Long userId, ReservationRequest request) {
        User user = requireUser(userId);
        Resource resource = resourceRepository.findByIdForUpdate(request.resourceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resource not found with id: " + request.resourceId()));

        if (!request.startTime().isBefore(request.endTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Start time must be before end time");
        }

        if (!request.startTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The reservation must start in the future");
        }

        if (!request.startTime().toLocalDate().equals(request.endTime().toLocalDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A reservation must start and end on the same day");
        }

        LocalTime open = resource.effectiveOpenTime();
        LocalTime close = resource.effectiveCloseTime();
        if (request.startTime().toLocalTime().isBefore(open)
                || request.endTime().toLocalTime().isAfter(close)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The reservation is outside the operating hours of this resource (" + open + " - " + close + ")");
        }

        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Resource is not available");
        }

        if (user.getRole() == Role.STUDENT && !resource.isStudentAccessible()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "This resource is not accessible to students");
        }

        if (reservationRepository.existsOverlap(
                resource.getId(), request.startTime(), request.endTime(), 0L)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "The requested time range overlaps another reservation");
        }

        if (maintenanceRepository.existsOverlap(
                resource.getId(), request.startTime(), request.endTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "The resource is under scheduled maintenance in the requested time range");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setResource(resource);
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.endTime());
        reservation.setPurpose(request.purpose().trim());
        reservation.setStatus(ReservationStatus.PENDING_APPROVAL);
        Reservation saved = reservationRepository.save(reservation);
        recordHistory(saved, user, ReservationStatus.PENDING_APPROVAL);
        return saved;
    }

    public List<Reservation> getMyReservations(Long userId) {
        requireUser(userId);
        return reservationRepository.findByUserIdOrderByStartTimeDesc(userId);
    }

    public Reservation getMyReservation(Long userId, Long reservationId) {
        return requireOwnReservation(userId, reservationId);
    }

    @Transactional
    public Reservation cancelMyReservation(Long userId, Long reservationId) {
        Reservation reservation = requireOwnReservation(userId, reservationId);

        if (reservation.getStatus() != ReservationStatus.PENDING_APPROVAL
                && reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only pending or approved reservations can be cancelled");
        }

        if (!LocalDateTime.now().isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A reservation can only be cancelled before its start time");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        recordHistory(saved, reservation.getUser(), ReservationStatus.CANCELLED);
        return saved;
    }

    /** Every status change of a reservation is written to approval_history */
    private void recordHistory(Reservation reservation, User actor, ReservationStatus newStatus) {
        ApprovalHistory history = new ApprovalHistory();
        history.setReservation(reservation);
        history.setActedBy(actor);
        history.setAction(newStatus);
        approvalHistoryRepository.save(history);
    }

    private Reservation requireOwnReservation(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reservation not found with id: " + reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reservation not found with id: " + reservationId);
        }

        return reservation;
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + userId));
    }

}
