package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.enums.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * True if a PENDING_APPROVAL or APPROVED reservation overlaps the time range.
     * Overlap rule: existing.start < newEnd AND existing.end > newStart.
     * excludeId to exclude the record being Updated (so it does not report a conflict on the record it self).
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

    /** "My reservations" / reservation history. */
    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    /** Reservation history of one resource. */
    List<Reservation> findByResourceIdOrderByStartTimeDesc(Long resourceId);

    /** Lab admin: reservations for resources of their department, filtered by status. */
    List<Reservation> findByResourceDepartmentIdAndStatusOrderByCreatedAtAsc(Long departmentId, ReservationStatus status);

    /** Resource usage: number of reservations of a resource with a given status. */
    long countByResourceIdAndStatus(Long resourceId, ReservationStatus status);

    // ---- administrator views (newest first) ----

    /** True if the resource has any reservation, whatever its status. */
    boolean existsByResourceId(Long resourceId);

    List<Reservation> findAllByOrderByCreatedAtDesc();

    List<Reservation> findByStatusOrderByCreatedAtDesc(ReservationStatus status);

    List<Reservation> findByResourceDepartmentIdOrderByCreatedAtDesc(Long departmentId);

    List<Reservation> findByResourceDepartmentIdAndStatusOrderByCreatedAtDesc(Long departmentId, ReservationStatus status);
}
