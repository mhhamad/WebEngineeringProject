package dev.webEng.project1.factory;

import dev.webEng.project1.Models.enums.ResourceType;

/** Chooses the factory for a type of resource. */
public class ResourceFactory {

    private ResourceFactory() {
    }

    public static AbstractResourceFactory forType(ResourceType type) {
        AbstractResourceFactory.require(type, "type");
        return switch (type) {
            case LABORATORY -> new LaboratoryFactory();
            case WORKSTATION -> new ComputerWorkstationFactory();
            case EQUIPMENT -> new ScientificEquipmentFactory();
            case MEETING_ROOM -> new MeetingRoomFactory();
        };
    }
}
