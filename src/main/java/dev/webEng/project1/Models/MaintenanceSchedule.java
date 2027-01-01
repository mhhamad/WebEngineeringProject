package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** A time window in which the resource cannot be reserved. */
@Entity
@Getter
@Setter
@Table(name = "maintenance_schedules", indexes =
        @Index(name = "idx_maintenance_resource_time", columnList = "resource_id, start_time, end_time"))
public class MaintenanceSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    private String reason;
}
