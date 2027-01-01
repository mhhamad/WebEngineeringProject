package dev.webEng.project1.factory;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.Resource;

public class LaboratoryFactory extends AbstractResourceFactory {

    @Override
    protected Resource newResource() {
        return new Laboratory();
    }

    @Override
    protected void checkRequiredFields(ResourceRequest req) {
        require(req.getLabNumber(), "labNumber");
        require(req.getSupervisor(), "supervisor");
        require(req.getAvailableWorkstations(), "availableWorkstations");
    }
}
