package dev.webEng.project1.DTO;

import java.time.LocalTime;

import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.factory.ValidResourceRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ValidResourceRequest
public class ResourceRequest {

    @NotNull private ResourceType type;
    @NotBlank private String name;
    private String description;
    @NotBlank private String location; 
    @NotNull @Positive private Integer capacity;
    private String imagePath;
    private LocalTime openTime;
    private LocalTime closeTime;
    private boolean studentAccessible = true;
    @NotNull private Long departmentId;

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