package dev.webEng.project1.DTO;

import java.time.LocalTime;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import lombok.Getter;

/**
 * One row of the search result, Only what the UI needs to show,
 * so we never expose the whole entity (and its nested objects)
 */
@Getter
public class ResourceSearchResult {

    private final Long id;
    private final String name;
    private final String description;
    private final ResourceType type;
    private final String location;
    private final Integer capacity;
    private final String imagePath;
    private final LocalTime openTime;
    private final LocalTime closeTime;
    private final ResourceStatus status;
    private final String facultyName;
    private final String departmentName;

    /**
     * true only when the resource is AVAILABLE
     * The UI uses it to show/hide the "Reserve" button
     * The real enforcement is still done by the reservation service
     */
    private final boolean canReserve;

    private ResourceSearchResult(Resource r) {
        this.id = r.getId();
        this.name = r.getName();
        this.description = r.getDescription();
        this.type = r.getType();
        this.location = r.getLocation();
        this.capacity = r.getCapacity();
        this.imagePath = r.getImagePath();
        this.openTime = r.getOpenTime();
        this.closeTime = r.getCloseTime();
        this.status = r.getStatus();
        this.departmentName = r.getDepartment().getName();
        this.facultyName = r.getDepartment().getFaculty().getName();
        this.canReserve = r.getStatus() == ResourceStatus.AVAILABLE;
    }

    public static ResourceSearchResult from(Resource r) {
        return new ResourceSearchResult(r);
    }
}
