package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.ScientificEquipment;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.DTO.ResourceRequest;

public class ScientificEquipmentFactory extends AbstractResourceFactory {

    @Override
    public Resource createResource(ResourceRequest req, Department department) {
        ScientificEquipment se = new ScientificEquipment();
        fillCommon(se, req, department);
        se.setType(ResourceType.EQUIPMENT);
        se.setModel(req.getModel());
        se.setSerialNumber(req.getSerialNumber());
        se.setUsageInstructions(req.getUsageInstructions());
        se.setRequiredTraining(req.getRequiredTraining());
        return se;
    }
}