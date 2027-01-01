package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.badRequest;
import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.forbidden;
import static dev.webEng.project1.Services.Errors.notFound;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.BusyPeriod;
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
import lombok.RequiredArgsConstructor;

/** Reservations of students and faculty members. */
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final MaintenanceScheduleRepository maintenanceRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final SystemSettingsService settingsService;

    /** When a resource is already taken from now on: reservations and maintenance, earliest first. */
    public List<BusyPeriod> getUpcomingBusyPeriods(Long resourceId) {
        LocalDateTime now = LocalDateTime.now();
        List<BusyPeriod> periods = new ArrayList<>();
        reservationRepository.findByResourceIdAndStatusInAndEndTimeAfter(resourceId, ReservationStatus.OPEN, now)
                .forEach(r -> periods.add(new BusyPeriod("Reserved", r.getStartTime(), r.getEndTime())));
        maintenanceRepository.findByResourceIdAndEndTimeAfter(resourceId, now)
                .forEach(m -> periods.add(new BusyPeriod("Maintenance", m.getStartTime(), m.getEndTime())));
        periods.sort(Comparator.comparing(BusyPeriod::startTime));
        return periods;
    }

    @Transactional
    public Reservation createReservation(User user, ReservationRequest request) {
        LocalDateTime start = request.startTime();
        LocalDateTime end = request.endTime();

        // lock first, so two requests for the same slot run one after the other
        resourceRepository.lockById(request.resourceId());
        Resource resource = resourceRepository.findById(request.resourceId())
                .orElseThrow(() -> notFound("Resource", request.resourceId()));

        if (!start.isBefore(end)) {
            throw badRequest("Start time must be before end time");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw badRequest("The reservation must start in the future");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw badRequest("A reservation must start and end on the same day");
        }
        int maxHours = settingsService.getSettings().getMaxReservationHours();
        if (start.plusHours(maxHours).isBefore(end)) {
            throw badRequest("A reservation cannot be longer than " + maxHours + " hours");
        }
        LocalTime open = resource.effectiveOpenTime();
        LocalTime close = resource.effectiveCloseTime();
        if (start.toLocalTime().isBefore(open) || end.toLocalTime().isAfter(close)) {
            throw badRequest("The reservation is outside the operating hours of this resource (" + open + " - " + close + ")");
        }
        if (user.getRole() == Role.STUDENT && !resource.isStudentAccessible()) {
            throw forbidden("This resource is not accessible to students");
        }
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw conflict("Resource is not available");
        }
        if (reservationRepository.existsOverlap(resource.getId(), start, end, 0L)) {
            throw conflict("The requested time range overlaps another reservation");
        }
        if (maintenanceRepository.existsOverlap(resource.getId(), start, end)) {
            throw conflict("The resource is under scheduled maintenance in the requested time range");
        }

        Reservation reservation = new Reservation(); // its status is PENDING_APPROVAL
        reservation.setUser(user);
        reservation.setResource(resource);
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setPurpose(request.purpose().trim());
        reservationRepository.save(reservation);
        historyRepository.save(new ApprovalHistory(reservation, user, null));
        return reservation;
    }

    public List<Reservation> getMyReservations(User user) {
        return reservationRepository.findByUserIdOrderByStartTimeDesc(user.getId());
    }

    @Transactional
    public Reservation cancelMyReservation(User user, Long reservationId) {
        resourceRepository.lockByReservationId(reservationId); // an administrator may be deciding right now
        Reservation reservation = reservationRepository.findById(reservationId)
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> notFound("Reservation", reservationId));

        if (!ReservationStatus.OPEN.contains(reservation.getStatus())) {
            throw conflict("Only pending or approved reservations can be cancelled");
        }
        if (!LocalDateTime.now().isBefore(reservation.getStartTime())) {
            throw conflict("A reservation can only be cancelled before its start time");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        historyRepository.save(new ApprovalHistory(reservation, user, null));
        return reservation;
    }
}
