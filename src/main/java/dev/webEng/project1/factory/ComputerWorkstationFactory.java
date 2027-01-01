package dev.webEng.project1.factory;

import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Resource;

public class ComputerWorkstationFactory extends AbstractResourceFactory {

    @Override
    protected Resource newResource() {
        return new ComputerWorkstation();
    }

    @Override
    protected void checkRequiredFields(ResourceRequest req) {
        require(req.getSpecifications(), "specifications");
        require(req.getOperatingSystem(), "operatingSystem");
    }
}
