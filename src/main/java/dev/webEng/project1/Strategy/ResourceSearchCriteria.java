package dev.webEng.project1.Strategy;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bag of everything the user may filter by.
 * A null (or blank) field means "do not filter on this"
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceSearchCriteria {
    private String name;
    private ResourceType type;
    private Long facultyId;
    private Long departmentId;
    private String location;
    private Integer minCapacity;
    private ResourceStatus status;

    // Date/time window (used in a later step). Format: 2026-12-25T10:00:00
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime start;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime end;

    // Workstation specifications / software / OS (used in a later step)
    private String specifications;
}
