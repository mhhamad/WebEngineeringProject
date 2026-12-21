package dev.webEng.project1.dto;

import java.time.LocalTime;

import dev.webEng.project1.Models.enums.ResourceType;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequest {

    private ResourceType type;
    private String name;
    private String description;
    private String location;
    private Integer capacity;
    private String imagePath;
    private LocalTime openTime;
    private LocalTime closeTime;
    private boolean studentAccessible = true;
    private Long departmentId;

    // Laboratory
    private String labNumber;
    private String supervisor;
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
    private Integer seatingCapacity;
    private String facilities;

}