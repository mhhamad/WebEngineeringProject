package dev.webEng.project1.DTO;

import java.time.LocalTime;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

/**
 * Body of PATCH /api/admin/resources/{id}.
 * Every field is optional: only the fields that are sent are changed.
 * The resource type and the status cannot be changed here
 * (the status has its own endpoint).
 */
@Getter
@Setter
public class ResourceUpdateRequest {

    // common
    private String name;
    private String description;
    private String location;
    @Positive
    private Integer capacity;
    private String imagePath;
    private LocalTime openTime;
    private LocalTime closeTime;
    private Boolean studentAccessible;
    private Long departmentId;

    // Laboratory
    private String labNumber;
    private String supervisor;
    @PositiveOrZero
    private Integer availableWorkstations;
    private String supportedActivities;

    // ComputerWorkstation
    private String specifications;
    private String installedSoftware;
    private String operatingSystem;

    // ScientificEquipment
    private String model;
    private String serialNumber;
    private String usageInstructions;
    private String requiredTraining;

    // MeetingRoom
    private String roomNumber;
    @Positive
    private Integer seatingCapacity;
    private String facilities;
}
