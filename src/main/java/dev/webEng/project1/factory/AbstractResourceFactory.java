package dev.webEng.project1.factory;

import static dev.webEng.project1.Services.Errors.badRequest;

import org.springframework.beans.BeanUtils;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Resource;

/** Factory Method pattern: each subclass creates one type of resource and knows its required fields. */
public abstract class AbstractResourceFactory {

    /** The factory method: a new, empty resource of the right class. */
    protected abstract Resource newResource();

    /** Refuses a form without the required fields of this type. */
    protected abstract void checkRequiredFields(ResourceRequest req);

    public Resource createResource(ResourceRequest req, Department department) {
        Resource resource = newResource();
        resource.setType(req.getType());
        fill(resource, req, department);
        return resource;
    }

    /** Copies the form into a new or an existing resource. */
    public void fill(Resource resource, ResourceRequest req, Department department) {
        if ((req.getOpenTime() == null) != (req.getCloseTime() == null)) {
            throw badRequest("The opening and closing times must be set together");
        }
        if (req.getOpenTime() != null && !req.getCloseTime().isAfter(req.getOpenTime())) {
            throw badRequest("The closing time must be after the opening time");
        }
        checkRequiredFields(req);
        // copies every field that has the same name in both classes; the type of a resource never changes
        BeanUtils.copyProperties(req, resource, "type");
        resource.setDepartment(department);
    }

    protected static void require(Object value, String field) {
        if (value == null || value.toString().isBlank()) {
            throw badRequest(field + " is required");
        }
    }
}
