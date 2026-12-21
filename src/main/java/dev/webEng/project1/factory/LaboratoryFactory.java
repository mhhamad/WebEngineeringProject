package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.DTO.ResourceRequest;

public class LaboratoryFactory extends AbstractResourceFactory {

    @Override
    public Resource createResource(ResourceRequest req, Department department) {
        Laboratory lab = new Laboratory();
        fillCommon(lab, req, department);
        lab.setType(ResourceType.LABORATORY);
        lab.setLabNumber(req.getLabNumber());
        lab.setSupervisor(req.getSupervisor());
        lab.setAvailableWorkstations(req.getAvailableWorkstations());
        lab.setSupportedActivities(req.getSupportedActivities());
        return lab;
    }
}