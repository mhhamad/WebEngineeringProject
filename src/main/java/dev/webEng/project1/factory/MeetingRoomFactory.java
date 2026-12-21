package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.MeetingRoom;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.DTO.ResourceRequest;

public class MeetingRoomFactory extends AbstractResourceFactory {

    @Override
    public Resource createResource(ResourceRequest req, Department department) {
        MeetingRoom mr = new MeetingRoom();
        fillCommon(mr, req, department);
        mr.setType(ResourceType.MEETING_ROOM);
        mr.setRoomNumber(req.getRoomNumber());
        mr.setSeatingCapacity(req.getSeatingCapacity());
        mr.setFacilities(req.getFacilities());
        return mr;
    }
}
