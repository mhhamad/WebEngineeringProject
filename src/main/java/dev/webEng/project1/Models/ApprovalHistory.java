package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.enums.ReservationStatus;

/** One row each time a reservation changes status (who, what, when, why). */
@Entity
@Getter
@Setter
@Table(name = "approval_history")
public class ApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "acted_by")
    private User actedBy;

    /** The status the reservation changed to. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus action;

    private String reason;

    private LocalDateTime actedAt = LocalDateTime.now();
}
