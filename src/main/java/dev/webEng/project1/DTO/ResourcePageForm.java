package dev.webEng.project1.DTO;

import java.time.LocalTime;

import org.springframework.web.multipart.MultipartFile;

import dev.webEng.project1.Models.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourcePageForm {

    private ResourceType type;
    private String name;
    private String description;
    private String location;
    private Integer capacity;
    private Long departmentId;
    private boolean studentAccessible = true;
    private LocalTime openTime;
    private LocalTime closeTime;

    private String labNumber;
    private String supervisor;
    private Integer availableWorkstations;
    private String supportedActivities;

    private String specifications;
    private String installedSoftware;
    private String operatingSystem;

    private String model;
    private String serialNumber;
    private String usageInstructions;
    private String requiredTraining;

    private String roomNumber;
    private Integer seatingCapacity;
    private String facilities;

    private MultipartFile image;
}
