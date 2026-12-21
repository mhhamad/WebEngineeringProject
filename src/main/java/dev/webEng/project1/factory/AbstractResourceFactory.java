package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.dto.ResourceRequest;

public abstract class AbstractResourceFactory {

    public abstract Resource createResource(ResourceRequest req, Department department);

    protected void fillCommon(Resource r, ResourceRequest req, Department department) {
        r.setName(req.getName());
        r.setDescription(req.getDescription());
        r.setLocation(req.getLocation());
        r.setCapacity(req.getCapacity());
        r.setImagePath(req.getImagePath());
        r.setOpenTime(req.getOpenTime());
        r.setCloseTime(req.getCloseTime());
        r.setStudentAccessible(req.isStudentAccessible());
        r.setDepartment(department);
    }
}