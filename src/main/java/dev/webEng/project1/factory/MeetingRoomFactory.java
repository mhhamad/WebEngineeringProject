package dev.webEng.project1.factory;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.MeetingRoom;
import dev.webEng.project1.Models.Resource;

public class MeetingRoomFactory extends AbstractResourceFactory {

    @Override
    protected Resource newResource() {
        return new MeetingRoom();
    }

    @Override
    protected void checkRequiredFields(ResourceRequest req) {
        require(req.getRoomNumber(), "roomNumber");
        require(req.getSeatingCapacity(), "seatingCapacity");
    }
}
