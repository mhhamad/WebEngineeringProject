package dev.webEng.project1.Repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.webEng.project1.Models.Resource;

import java.util.List;
import java.util.Optional;

/** JpaSpecificationExecutor lets each search Strategy return a Specification. */
public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    /**
     * SELECT ... FOR UPDATE on the resource row. Call this first inside the reservation
     * transaction so that two simultaneous requests for the same resource run one after
     * the other (needs @Transactional).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Resource r where r.id = :id")// needed because findByIdForUpdate is not a standerd method 
    Optional<Resource> findByIdForUpdate(@Param("id") Long id);

    /** Resources a lab admin manages (same department). */
    List<Resource> findByDepartmentId(Long departmentId);
}
