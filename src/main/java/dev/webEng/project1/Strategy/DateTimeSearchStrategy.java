package dev.webEng.project1.Strategy;

import static dev.webEng.project1.Services.Errors.badRequest;

import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/**
 * "Free between start and end" filter. Start and end must be given together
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
        if (start == null && end == null) {
            return null; // no condition
        }
        if (start == null || end == null || !end.isAfter(start)) {
            throw badRequest("start and end must both be given, and end must be after start");
        }
        return isOpen(start, end)
                .and(Specification.not(overlaps(Reservation.class, start, end)))
                .and(Specification.not(overlaps(MaintenanceSchedule.class, start, end)));
    }

    /** Rules 1 and 2 */
    private Specification<Resource> isOpen(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            if (!start.toLocalDate().equals(end.toLocalDate())) {
                return cb.disjunction(); // a window over several days is never inside one day's hours
            }
            // a resource without its own hours uses the default 08:00 - 17:00
            return cb.and(
                    cb.equal(root.get("status"), ResourceStatus.AVAILABLE),
                    cb.lessThanOrEqualTo(
                            cb.coalesce(root.<LocalTime>get("openTime"), Resource.DEFAULT_OPEN_TIME),
                            start.toLocalTime()),
                    cb.greaterThanOrEqualTo(
                            cb.coalesce(root.<LocalTime>get("closeTime"), Resource.DEFAULT_CLOSE_TIME),
                            end.toLocalTime()));
        };
    }

    /** Rules 3 and 4: a reservation or maintenance period of the same resource overlaps the window */
    private <T> Specification<Resource> overlaps(Class<T> type, LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<T> period = subquery.from(type);
            Predicate counts = type == Reservation.class
                    ? period.get("status").in(ReservationStatus.OPEN) : cb.conjunction();
            subquery.select(period.get("id")).where(
                    counts,
                    cb.equal(period.get("resource"), root),
                    cb.lessThan(period.get("startTime"), end),
                    cb.greaterThan(period.get("endTime"), start));
            return cb.exists(subquery);
        };
    }
}
