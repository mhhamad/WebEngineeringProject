package dev.webEng.project1.Strategy;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/**
 * "Free between start and end" filter. Active only when BOTH start and end are given
 * A resource matches when ALL of these are true:
 *   1. its status is AVAILABLE
 *   2. it is inside its operating hours (same day, openTime <= start and end <= closeTime; default 08:00 - 17:00)
 *   3. NO pending/approved reservation overlaps the window
 *   4. NO maintenance period overlaps the window
 * Overlap rule: existing.start < windowEnd AND existing.end > windowStart
 */
@Component
public class DateTimeSearchStrategy implements ResourceSearchStrategy {

    @Override
    public Specification<Resource> build(ResourceSearchCriteria criteria) {
        LocalDateTime start = criteria.getStart();
        LocalDateTime end = criteria.getEnd();
        if (start == null || end == null) {
            return null; // no condition
        }

        return (root, query, cb) -> {
            // 1) status
            Predicate available = cb.equal(root.get("status"), ResourceStatus.AVAILABLE);

            // 2) operating hours (a resource without its own hours uses the default 08:00 - 17:00)
            Predicate withinHours;
            if (start.toLocalDate().equals(end.toLocalDate())) {
                Expression<LocalTime> open = cb.coalesce(root.<LocalTime>get("openTime"), Resource.DEFAULT_OPEN_TIME);
                Expression<LocalTime> close = cb.coalesce(root.<LocalTime>get("closeTime"), Resource.DEFAULT_CLOSE_TIME);
                withinHours = cb.and(
                        cb.lessThanOrEqualTo(open, start.toLocalTime()),
                        cb.greaterThanOrEqualTo(close, end.toLocalTime()));
            } else {
                withinHours = cb.disjunction(); // a window over several days is never inside one day's hours
            }

            // 3) no overlapping reservation
            Subquery<Long> reservations = query.subquery(Long.class);
            Root<Reservation> r = reservations.from(Reservation.class);
            reservations.select(r.<Long>get("id")).where(
                    cb.equal(r.get("resource"), root),
                    r.get("status").in(List.of(ReservationStatus.PENDING_APPROVAL, ReservationStatus.APPROVED)),
                    cb.lessThan(r.<LocalDateTime>get("startTime"), end),
                    cb.greaterThan(r.<LocalDateTime>get("endTime"), start));

            // 4) no overlapping maintenance
            Subquery<Long> maintenance = query.subquery(Long.class);
            Root<MaintenanceSchedule> m = maintenance.from(MaintenanceSchedule.class);
            maintenance.select(m.<Long>get("id")).where(
                    cb.equal(m.get("resource"), root),
                    cb.lessThan(m.<LocalDateTime>get("startTime"), end),
                    cb.greaterThan(m.<LocalDateTime>get("endTime"), start));

            return cb.and(available, withinHours, cb.not(cb.exists(reservations)), cb.not(cb.exists(maintenance)));
        };
    }
}
