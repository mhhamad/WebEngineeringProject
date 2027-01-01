package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.webEng.project1.Models.MaintenanceSchedule;

import java.time.LocalDateTime;
import java.util.List;

public interface MaintenanceScheduleRepository extends JpaRepository<MaintenanceSchedule, Long> {

    /** True if a maintenance window overlaps the requested time range. */
    @Query("""
            select count(m) > 0 from MaintenanceSchedule m
            where m.resource.id = :resourceId
              and m.startTime < :end and m.endTime > :start
            """)
    boolean existsOverlap(@Param("resourceId") Long resourceId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    boolean existsByResourceId(Long resourceId);

    List<MaintenanceSchedule> findByResourceIdOrderByStartTimeDesc(Long resourceId);

    /** Maintenance of a resource that is not over yet. */
    List<MaintenanceSchedule> findByResourceIdAndEndTimeAfter(Long resourceId, LocalDateTime time);
}
