package dev.webEng.project1.factory;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.ScientificEquipment;
import dev.webEng.project1.Models.Resource;

public class ScientificEquipmentFactory extends AbstractResourceFactory {

    @Override
    protected Resource newResource() {
        return new ScientificEquipment();
    }

    @Override
    protected void checkRequiredFields(ResourceRequest req) {
        require(req.getModel(), "model");
        require(req.getSerialNumber(), "serialNumber");
    }
}
