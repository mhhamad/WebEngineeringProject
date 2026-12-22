package dev.webEng.project1.DTO;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.MeetingRoom;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.ScientificEquipment;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import lombok.Getter;

/**
 * Full view of one resource : the common fields plus the fields of its own type
 * Fields that do not belong to the type are left out of the JSON
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceDetailResponse {

    // common
    private Long id;
    private ResourceType type;
    private String name;
    private String description;
    private String location;
    private Integer capacity;
    private String imagePath;
    private ResourceStatus status;
    private LocalTime openTime;
    private LocalTime closeTime;
    private boolean studentAccessible;
    private Long facultyId;
    private String facultyName;
    private Long departmentId;
    private String departmentName;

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

    private ResourceDetailResponse() {
    }

    public static ResourceDetailResponse from(Resource r) {
        ResourceDetailResponse d = new ResourceDetailResponse();
        d.id = r.getId();
        d.type = r.getType();
        d.name = r.getName();
        d.description = r.getDescription();
        d.location = r.getLocation();
        d.capacity = r.getCapacity();
        d.imagePath = r.getImagePath();
        d.status = r.getStatus();
        d.openTime = r.getOpenTime();
        d.closeTime = r.getCloseTime();
        d.studentAccessible = r.isStudentAccessible();
        d.departmentId = r.getDepartment().getId();
        d.departmentName = r.getDepartment().getName();
        d.facultyId = r.getDepartment().getFaculty().getId();
        d.facultyName = r.getDepartment().getFaculty().getName();

        if (r instanceof Laboratory lab) {
            d.labNumber = lab.getLabNumber();
            d.supervisor = lab.getSupervisor();
            d.availableWorkstations = lab.getAvailableWorkstations();
            d.supportedActivities = lab.getSupportedActivities();
        } else if (r instanceof ComputerWorkstation ws) {
            d.specifications = ws.getSpecifications();
            d.installedSoftware = ws.getInstalledSoftware();
            d.operatingSystem = ws.getOperatingSystem();
        } else if (r instanceof ScientificEquipment eq) {
            d.model = eq.getModel();
            d.serialNumber = eq.getSerialNumber();
            d.usageInstructions = eq.getUsageInstructions();
            d.requiredTraining = eq.getRequiredTraining();
        } else if (r instanceof MeetingRoom room) {
            d.roomNumber = room.getRoomNumber();
            d.seatingCapacity = room.getSeatingCapacity();
            d.facilities = room.getFacilities();
        }
        return d;
    }
}
