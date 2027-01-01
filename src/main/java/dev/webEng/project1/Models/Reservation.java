package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import dev.webEng.project1.Models.enums.ReservationStatus;

import java.time.LocalDateTime;

/** PENDING_APPROVAL and APPROVED reservations block the time slot. */
@Entity
@Getter
@Setter
@Table(name = "reservations", indexes = {
        @Index(name = "idx_reservations_resource_time", columnList = "resource_id, start_time, end_time"),
        @Index(name = "idx_reservations_user", columnList = "user_id"),
        @Index(name = "idx_reservations_status", columnList = "status")
})
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /** For example study, teaching or research. */
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING_APPROVAL;

    private String rejectionReason;

    private LocalDateTime createdAt = LocalDateTime.now();
}
