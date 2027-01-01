package dev.webEng.project1.Strategy;

import java.time.LocalDateTime;

import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

/**
 * Bag of everything the user may filter by.
 * A null (or blank) field means "do not filter on this"
 */
@Getter
@Setter
public class ResourceSearchCriteria {
    private String name;
    private ResourceType type;
    private Long facultyId;
    private Long departmentId;
    private String location;
    private Integer minCapacity;
    private ResourceStatus status;

    // Date/time window: both or none. Format: 2026-12-25T10:00:00
    private LocalDateTime start;
    private LocalDateTime end;

    // Specifications of workstations and scientific equipment
    private String specifications;
}
