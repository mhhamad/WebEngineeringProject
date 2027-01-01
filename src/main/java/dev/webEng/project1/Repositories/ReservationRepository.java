package dev.webEng.project1.Repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.enums.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * True if a PENDING_APPROVAL or APPROVED reservation overlaps the time range.
     * Overlap rule: existing.start < newEnd AND existing.end > newStart.
     * excludeId: a reservation that is ignored, so it does not overlap itself (0 = none).
     */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.resource.id = :resourceId
              and r.id <> :excludeId
              and r.status in (dev.webEng.project1.Models.enums.ReservationStatus.PENDING_APPROVAL,
                               dev.webEng.project1.Models.enums.ReservationStatus.APPROVED)
              and r.startTime < :end and r.endTime > :start
            """)
    boolean existsOverlap(@Param("resourceId") Long resourceId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("excludeId") Long excludeId);

    boolean existsByResourceId(Long resourceId);

    /** "My reservations". */
    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    /** Reservation history of one resource. */
    List<Reservation> findByResourceIdOrderByStartTimeDesc(Long resourceId);

    /** Reservations of a resource that are not over yet, for the given statuses. */
    List<Reservation> findByResourceIdAndStatusInAndEndTimeAfter(
            Long resourceId, List<ReservationStatus> statuses, LocalDateTime time);

    /** System admin: every reservation. */
    List<Reservation> findAllByOrderByCreatedAtDesc();

    /** Lab admin: the reservations of their department. */
    List<Reservation> findByResourceDepartmentIdOrderByCreatedAtDesc(Long departmentId);
}
