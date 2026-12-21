package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.dto.ResourceRequest;

public class ResourceFactory {

    private ResourceFactory() {
    }

    public static Resource create(ResourceType type, ResourceRequest req, Department department) {
        switch (type) {
            case LABORATORY:
                return new LaboratoryFactory().createResource(req, department);
            case WORKSTATION:
                return new ComputerWorkstationFactory().createResource(req, department);
            case EQUIPMENT:
                return new ScientificEquipmentFactory().createResource(req, department);
            case MEETING_ROOM:
                return new MeetingRoomFactory().createResource(req, department);
            default:
                throw new IllegalArgumentException("Unsupported resource type: " + type);
        }
    }
}