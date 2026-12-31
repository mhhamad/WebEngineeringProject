package dev.webEng.project1.Services;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.ReservationStatisticsResponse;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ApprovalHistoryRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.ResourceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Reservation decisions and maintenance scheduling for administrators.
 * - SYSTEM_ADMIN: every reservation and resource.
 * - LAB_ADMIN: only the resources of his own department.
 * Every decision locks the resource row first (same lock as creating a reservation),
 * so two reservations that overlap can never both be approved.
 */
@Service
public class ReservationAdminService {

    private final ReservationRepository reservationRepository;
    private final ApprovalHistoryRepository approvalRepository;
    private final ResourceRepository resourceRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public ReservationAdminService(ReservationRepository reservationRepository,
                                   ApprovalHistoryRepository approvalRepository,
                                   ResourceRepository resourceRepository,
                                   MaintenanceScheduleRepository maintenanceRepository) {
        this.reservationRepository = reservationRepository;
        this.approvalRepository = approvalRepository;
        this.resourceRepository = resourceRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    // ==================== reservations: view ====================

    /** Reservations of the resources the admin manages, newest first. Optional status filter. */
    @Transactional(readOnly = true)
    public List<Reservation> getReservations(User actor, ReservationStatus status) {
        requireManager(actor);
        if (actor.getRole() == Role.SYSTEM_ADMIN) {
            return status == null
                    ? reservationRepository.findAllByOrderByCreatedAtDesc()
                    : reservationRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        Long departmentId = actor.getDepartment().getId();
        return status == null
                ? reservationRepository.findByResourceDepartmentIdOrderByCreatedAtDesc(departmentId)
                : reservationRepository.findByResourceDepartmentIdAndStatusOrderByCreatedAtDesc(departmentId, status);
    }

    /** Reservation statistics of everything this administrator manages. */
    @Transactional(readOnly = true)
    public ReservationStatisticsResponse getStatistics(User actor) {
        List<Reservation> reservations = getReservations(actor, null);
        Map<ReservationStatus, Long> byStatus = new EnumMap<>(ReservationStatus.class);
        for (ReservationStatus s : ReservationStatus.values()) {
            byStatus.put(s, 0L);
        }
        for (Reservation r : reservations) {
            byStatus.merge(r.getStatus(), 1L, Long::sum);
        }
        return new ReservationStatisticsResponse(reservations.size(), byStatus);
    }

    @Transactional(readOnly = true)
    public List<ApprovalHistory> getHistory(User actor, Long reservationId) {
        requireManager(actor);
        Reservation reservation = requireReservation(reservationId);
        requireCanManage(actor, reservation.getResource().getDepartment().getId());
        return approvalRepository.findByReservationIdOrderByActedAtAsc(reservationId);
    }

    // ==================== reservations: decisions ====================

    @Transactional
    public Reservation approve(User actor, Long reservationId) {
        Reservation reservation = lockForDecision(actor, reservationId);
        requireStatus(reservation, "Only a pending reservation can be approved", ReservationStatus.PENDING_APPROVAL);

        Resource resource = reservation.getResource();
        if (!reservation.getEndTime().isAfter(LocalDateTime.now())) {
            throw conflict("This reservation has already ended");
        }
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw conflict("The resource is not available");
        }
        if (reservationRepository.existsOverlap(resource.getId(),
                reservation.getStartTime(), reservation.getEndTime(), reservation.getId())) {
            throw conflict("The reservation overlaps another pending or approved reservation");
        }
        if (maintenanceRepository.existsOverlap(resource.getId(),
                reservation.getStartTime(), reservation.getEndTime())) {
            throw conflict("The resource is under scheduled maintenance in that time range");
        }

        changeStatus(reservation, List.of(ReservationStatus.PENDING_APPROVAL), ReservationStatus.APPROVED);
        reservation.setRejectionReason(null);
        record(reservation, actor, ReservationStatus.APPROVED, null);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation reject(User actor, Long reservationId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw badRequest("A rejection reason is required");
        }
        Reservation reservation = lockForDecision(actor, reservationId);
        requireStatus(reservation, "Only a pending reservation can be rejected", ReservationStatus.PENDING_APPROVAL);

        changeStatus(reservation, List.of(ReservationStatus.PENDING_APPROVAL), ReservationStatus.REJECTED);
        reservation.setRejectionReason(reason.trim());
        record(reservation, actor, ReservationStatus.REJECTED, reason.trim());
        return reservationRepository.save(reservation);
    }

    /** An administrator may cancel a pending or approved reservation when necessary. */
    @Transactional
    public Reservation cancel(User actor, Long reservationId, String reason) {
        Reservation reservation = lockForDecision(actor, reservationId);
        requireStatus(reservation, "Only a pending or approved reservation can be cancelled",
                ReservationStatus.PENDING_APPROVAL, ReservationStatus.APPROVED);

        changeStatus(reservation,
                List.of(ReservationStatus.PENDING_APPROVAL, ReservationStatus.APPROVED), ReservationStatus.CANCELLED);
        record(reservation, actor, ReservationStatus.CANCELLED,
                reason == null || reason.isBlank() ? null : reason.trim());
        return reservationRepository.save(reservation);
    }

    /** Only an approved reservation that has already started can be marked as completed. */
    @Transactional
    public Reservation complete(User actor, Long reservationId) {
        Reservation reservation = lockForDecision(actor, reservationId);
        requireStatus(reservation, "Only an approved reservation can be completed", ReservationStatus.APPROVED);
        if (reservation.getStartTime().isAfter(LocalDateTime.now())) {
            throw conflict("The reservation has not started yet");
        }

        changeStatus(reservation, List.of(ReservationStatus.APPROVED), ReservationStatus.COMPLETED);
        record(reservation, actor, ReservationStatus.COMPLETED, null);
        return reservationRepository.save(reservation);
    }

    // ==================== maintenance ====================

    @Transactional
    public MaintenanceSchedule scheduleMaintenance(User actor, Long resourceId, MaintenanceRequest request) {
        requireManager(actor);
        lockResourceRow(resourceId);
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
        requireCanManage(actor, resource.getDepartment().getId());

        if (!request.startTime().isBefore(request.endTime())) {
            throw badRequest("Start time must be before end time");
        }
        if (!request.endTime().isAfter(LocalDateTime.now())) {
            throw badRequest("The maintenance window must end in the future");
        }
        if (reservationRepository.existsOverlap(resourceId, request.startTime(), request.endTime(), 0L)) {
            throw conflict("There are pending or approved reservations in that time range; "
                    + "reject or cancel them first");
        }
        if (maintenanceRepository.existsOverlap(resourceId, request.startTime(), request.endTime())) {
            throw conflict("The time range overlaps another maintenance window");
        }

        MaintenanceSchedule maintenance = new MaintenanceSchedule();
        maintenance.setResource(resource);
        maintenance.setStartTime(request.startTime());
        maintenance.setEndTime(request.endTime());
        maintenance.setReason(request.reason().trim());
        return maintenanceRepository.save(maintenance);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceSchedule> getMaintenance(User actor, Long resourceId) {
        requireManager(actor);
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
        requireCanManage(actor, resource.getDepartment().getId());
        return maintenanceRepository.findByResourceIdOrderByStartTimeDesc(resourceId);
    }

    // ==================== helpers ====================

    /**
     * Checks the rights, locks the resource row, then reloads the reservation,
     * so the status that is checked is the one another request may just have committed.
     */
    private Reservation lockForDecision(User actor, Long reservationId) {
        requireManager(actor);
        Reservation reservation = requireReservation(reservationId);
        Long resourceId = reservation.getResource().getId();
        requireCanManage(actor, reservation.getResource().getDepartment().getId());

        lockResourceRow(resourceId);
        entityManager.flush(); // write pending changes first, refresh would throw them away
        entityManager.refresh(reservation);
        return reservation;
    }

    /** One approval_history row: who changed the reservation to which status, and why. */
    /**
     * Locks the row of the resource until the end of the transaction (select ... for update on the
     * plain resources table). Everything that decides about the reservations of one resource waits here.
     */
    private void lockResourceRow(Long resourceId) {
        List<?> rows = entityManager
                .createNativeQuery("select id from resources where id = :id for update")
                .setParameter("id", resourceId)
                .getResultList();
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId);
        }
    }

    /**
     * Changes the status with ONE conditional UPDATE ("... where status is still one of the expected ones").
     * The database lets only one of two simultaneous decisions win, whatever happens with the locks.
     */
    private void changeStatus(Reservation reservation, List<ReservationStatus> expected, ReservationStatus newStatus) {
        int updated = entityManager
                .createQuery("update Reservation r set r.status = :newStatus where r.id = :id and r.status in (:expected)")
                .setParameter("newStatus", newStatus)
                .setParameter("id", reservation.getId())
                .setParameter("expected", expected)
                .executeUpdate();
        if (updated != 1) {
            throw conflict("The reservation was just changed by someone else; reload it and try again");
        }
        reservation.setStatus(newStatus);
    }

    private void record(Reservation reservation, User actor, ReservationStatus newStatus, String reason) {
        ApprovalHistory history = new ApprovalHistory();
        history.setReservation(reservation);
        history.setActedBy(actor);
        history.setAction(newStatus);
        history.setReason(reason);
        approvalRepository.save(history);
    }

    private void requireStatus(Reservation reservation, String message, ReservationStatus... allowed) {
        for (ReservationStatus s : allowed) {
            if (reservation.getStatus() == s) {
                return;
            }
        }
        throw conflict(message + " (current status: " + reservation.getStatus() + ")");
    }

    private void requireManager(User actor) {
        if (actor == null || (actor.getRole() != Role.SYSTEM_ADMIN && actor.getRole() != Role.LAB_ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can do this");
        }
    }

    /** SYSTEM_ADMIN: any department. LAB_ADMIN: only his own department. */
    private void requireCanManage(User actor, Long departmentId) {
        if (actor.getRole() == Role.SYSTEM_ADMIN) {
            return;
        }
        if (!actor.getDepartment().getId().equals(departmentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only manage reservations of your own department");
        }
    }

    private Reservation requireReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found with id: " + reservationId));
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
