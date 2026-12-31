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

    public static ResourceRequest from(ResourcePageForm form) {
        ResourceRequest request = new ResourceRequest();
        request.setType(form.getType());
        request.setName(form.getName());
        request.setDescription(form.getDescription());
        request.setLocation(form.getLocation());
        request.setCapacity(form.getCapacity());
        request.setDepartmentId(form.getDepartmentId());
        request.setStudentAccessible(form.isStudentAccessible());
        request.setOpenTime(form.getOpenTime());
        request.setCloseTime(form.getCloseTime());
        request.setLabNumber(form.getLabNumber());
        request.setSupervisor(form.getSupervisor());
        request.setAvailableWorkstations(form.getAvailableWorkstations());
        request.setSupportedActivities(form.getSupportedActivities());
        request.setSpecifications(form.getSpecifications());
        request.setInstalledSoftware(form.getInstalledSoftware());
        request.setOperatingSystem(form.getOperatingSystem());
        request.setModel(form.getModel());
        request.setSerialNumber(form.getSerialNumber());
        request.setUsageInstructions(form.getUsageInstructions());
        request.setRequiredTraining(form.getRequiredTraining());
        request.setRoomNumber(form.getRoomNumber());
        request.setSeatingCapacity(form.getSeatingCapacity());
        request.setFacilities(form.getFacilities());
        return request;
    }

}