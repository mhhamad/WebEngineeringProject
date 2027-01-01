package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.badRequest;
import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.notFound;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.Models.ApprovalHistory;
import dev.webEng.project1.Models.MaintenanceSchedule;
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
import lombok.RequiredArgsConstructor;

/**
 * Reservation decisions, usage and maintenance scheduling for administrators.
 * - SYSTEM_ADMIN: every reservation and resource.
 * - LAB_ADMIN: only the resources of their own department.
 * Every decision locks the resource row first (same lock as creating a reservation),
 * so two reservations that overlap can never both be approved.
 */
@Service
@RequiredArgsConstructor
public class ReservationAdminService {

    private final ReservationRepository reservationRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final ResourceRepository resourceRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;
    private final ResourceAdminService resourceAdminService;

    // ==================== view ====================

    /** Reservations of the resources the administrator manages, newest first. */
    public List<Reservation> getReservations(User actor) {
        if (actor.getRole() == Role.SYSTEM_ADMIN) {
            return reservationRepository.findAllByOrderByCreatedAtDesc();
        }
        ResourceAdminService.requireCanManage(actor, actor.getDepartment());
        return reservationRepository.findByResourceDepartmentIdOrderByCreatedAtDesc(actor.getDepartment().getId());
    }

    /** Reservation history of one resource. */
    public List<Reservation> getReservations(User actor, Long resourceId) {
        resourceAdminService.getResource(actor, resourceId); // checks the rights
        return reservationRepository.findByResourceIdOrderByStartTimeDesc(resourceId);
    }

    public Reservation getReservation(User actor, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> notFound("Reservation", reservationId));
        ResourceAdminService.requireCanManage(actor, reservation.getResource().getDepartment());
        return reservation;
    }

    public List<ApprovalHistory> getHistory(User actor, Long reservationId) {
        getReservation(actor, reservationId); // checks the rights
        return historyRepository.findByReservationIdOrderByActedAtAsc(reservationId);
    }

    /** Statistics: the number of reservations in each status, including the ones with none. */
    public Map<ReservationStatus, Long> countByStatus(List<Reservation> reservations) {
        Map<ReservationStatus, Long> counts = new EnumMap<>(ReservationStatus.class);
        for (ReservationStatus status : ReservationStatus.values()) {
            counts.put(status, reservations.stream().filter(r -> r.getStatus() == status).count());
        }
        return counts;
    }

    /** Utilization: the total length of the approved and completed reservations. */
    public double reservedHours(List<Reservation> reservations) {
        return reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.APPROVED
                        || r.getStatus() == ReservationStatus.COMPLETED)
                .mapToLong(r -> Duration.between(r.getStartTime(), r.getEndTime()).toMinutes())
                .sum() / 60.0;
    }

    // ==================== decisions ====================

    @Transactional
    public Reservation approve(User actor, Long reservationId) {
        Reservation reservation = lockForDecision(actor, reservationId, List.of(ReservationStatus.PENDING_APPROVAL));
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
        return changeStatus(reservation, actor, ReservationStatus.APPROVED, null);
    }

    @Transactional
    public Reservation reject(User actor, Long reservationId, String reason) {
        if (reason.isBlank()) {
            throw badRequest("A rejection reason is required");
        }
        Reservation reservation = lockForDecision(actor, reservationId, List.of(ReservationStatus.PENDING_APPROVAL));
        reservation.setRejectionReason(reason.trim());
        return changeStatus(reservation, actor, ReservationStatus.REJECTED, reason.trim());
    }

    @Transactional
    public Reservation cancel(User actor, Long reservationId) {
        Reservation reservation = lockForDecision(actor, reservationId, ReservationStatus.OPEN);
        return changeStatus(reservation, actor, ReservationStatus.CANCELLED, null);
    }

    /** Only an approved reservation that has already started can be marked as completed. */
    @Transactional
    public Reservation complete(User actor, Long reservationId) {
        Reservation reservation = lockForDecision(actor, reservationId, List.of(ReservationStatus.APPROVED));
        if (reservation.getStartTime().isAfter(LocalDateTime.now())) {
            throw conflict("The reservation has not started yet");
        }
        return changeStatus(reservation, actor, ReservationStatus.COMPLETED, null);
    }

    // ==================== maintenance ====================

    @Transactional
    public MaintenanceSchedule scheduleMaintenance(User actor, Long resourceId, MaintenanceRequest request) {
        resourceRepository.lockById(resourceId);
        Resource resource = resourceAdminService.getResource(actor, resourceId);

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

    public List<MaintenanceSchedule> getMaintenance(User actor, Long resourceId) {
        resourceAdminService.getResource(actor, resourceId); // checks the rights
        return maintenanceRepository.findByResourceIdOrderByStartTimeDesc(resourceId);
    }

    // ==================== helpers ====================

    /** Locks first and reads the reservation after it, so its status is the latest one. */
    private Reservation lockForDecision(User actor, Long reservationId, List<ReservationStatus> allowed) {
        resourceRepository.lockByReservationId(reservationId);
        Reservation reservation = getReservation(actor, reservationId);
        if (!allowed.contains(reservation.getStatus())) {
            throw conflict("This is not possible for a reservation that is "
                    + reservation.getStatus().name().toLowerCase().replace('_', ' '));
        }
        return reservation;
    }

    private Reservation changeStatus(Reservation reservation, User actor, ReservationStatus status, String reason) {
        reservation.setStatus(status);
        historyRepository.save(new ApprovalHistory(reservation, actor, reason));
        return reservation;
    }
}
