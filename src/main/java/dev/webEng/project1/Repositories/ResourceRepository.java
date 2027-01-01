package dev.webEng.project1.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.webEng.project1.Models.Resource;

/** JpaSpecificationExecutor lets each search Strategy return a Specification. */
public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    /**
     * Locks the row of the resource until the end of the transaction. Everything that decides about the
     * reservations of a resource calls this (or the method below) first, and only then reads the data,
     * so simultaneous requests for the same resource run one after the other.
     */
    @Query(value = "select id from resources where id = :id for update", nativeQuery = true)
    Optional<Long> lockById(@Param("id") Long id);

    /** The same lock, for the resource of a reservation. */
    @Query(value = """
            select id from resources
            where id = (select resource_id from reservations where id = :reservationId) for update
            """, nativeQuery = true)
    Optional<Long> lockByReservationId(@Param("reservationId") Long reservationId);

    /** Resources a lab admin manages (same department). */
    List<Resource> findByDepartmentId(Long departmentId);
}
