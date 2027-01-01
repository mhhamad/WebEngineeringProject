package dev.webEng.project1.DTO;

import java.time.LocalTime;

import dev.webEng.project1.Models.enums.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

/**
 * The form that creates or edits a resource. Only the fields of the resource's own type are filled in;
 * the factory of that type checks the required ones.
 */
@Getter
@Setter
public class ResourceRequest {

    /** Chosen when the resource is created, and ignored when it is edited */
    private ResourceType type;
    @NotBlank private String name;
    private String description;
    @NotBlank private String location;
    @NotNull @Positive private Integer capacity;
    private LocalTime openTime;
    private LocalTime closeTime;
    /** A browser sends nothing for an unticked checkbox, so the default must be false */
    private boolean studentAccessible;
    @NotNull private Long departmentId;
    private Long categoryId; // optional

    // Laboratory
    private String labNumber;
    private String supervisor;
    @PositiveOrZero private Integer availableWorkstations;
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
    @Positive private Integer seatingCapacity;
    private String facilities;
}
