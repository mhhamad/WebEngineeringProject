
package dev.webEng.project1.factory;

import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.dto.ResourceRequest;

public class ComputerWorkstationFactory extends AbstractResourceFactory {

    @Override
    public Resource createResource(ResourceRequest req, Department department) {
        ComputerWorkstation ws = new ComputerWorkstation();
        fillCommon(ws, req, department);
        ws.setType(ResourceType.WORKSTATION);
        ws.setSpecifications(req.getSpecifications());
        ws.setInstalledSoftware(req.getInstalledSoftware());
        ws.setOperatingSystem(req.getOperatingSystem());
        return ws;
    }
}