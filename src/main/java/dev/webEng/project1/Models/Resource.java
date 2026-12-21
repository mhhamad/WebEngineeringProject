package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

import dev.webEng.project1.Models.enums.*;

/**
 * Supertype. Each resource type has its own table (joined inheritance) holding
 * the
 * type-specific columns. Objects are created by ResourceFactory.
 * "Delete" = set status INACTIVE, so reservation history is kept.
 */
@Entity
@Getter
@Setter
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "resources")
public abstract class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType type;

    private String location;

    private Integer capacity;

    private String imagePath; // the image URI

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceStatus status = ResourceStatus.AVAILABLE;

    private LocalTime openTime;

    private LocalTime closeTime;

    /** false = faculty members only. */
    private boolean studentAccessible = true;

    /** The lab admins of this department manage the resource. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "department_id")
    private Department department;
}
